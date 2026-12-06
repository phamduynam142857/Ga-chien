# profile — Hồ sơ người chơi: lưu/đọc file, cây kỹ năng, kho vũ khí, tiến trình cốt truyện

## 1. Mục đích
Thư mục chứa dữ liệu bền vững của người chơi giữa các ván (level, EXP, vàng, kỹ năng đã học, vũ khí đã mua, màn đã thắng, lựa chọn cốt truyện, tùy chọn) cùng cơ chế ghi/đọc file lưu.
Tách riêng khỏi `Player` vì `Player` chỉ tồn tại trong một ván, còn hồ sơ phải sống lâu dài và được lưu xuống đĩa. Các lớp ở đây không phụ thuộc giao diện.

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `Saveable.java` | Interface cho đối tượng ghi/đọc được file lưu (mỗi lớp dùng tiền tố khóa riêng) | `toProperties(Properties, String prefix)`, `fromProperties(Properties, String prefix)` |
| `PlayerProfile.java` | Hồ sơ tổng: gom các phần con, quy tắc mở khóa màn/boss/Vô tận/Quạ Sấm, kỷ lục Vô tận | `createDefault()`, `setProgress()`, `addGold()`, `spendGold()`, `isStageUnlocked()`, `markStageCleared()`, `isBossUnlocked()`, `isEndlessUnlocked()`, `isThunderCrowUnlocked()`, `recordEndless()`, `SAVE_VERSION` |
| `SaveManager.java` | Nạp/lưu `PlayerProfile` vào file `.properties`, xử lý file hỏng, sao lưu | `load()`, `save(PlayerProfile)`, `backupToOld()`, `exists()`, `getLastWarning()`, `getSaveFile()` |
| `SkillTree.java` | Cây kỹ năng: cấp đã học của 9 kỹ năng, điểm kỹ năng | `getRank()`, `getEarnedPoints()`, `getAvailablePoints()`, `canLearn()`, `learn()` |
| `WeaponInventory.java` | Kho vũ khí: loại đã mua, loại đang chọn, cấp nâng cấp vĩnh viễn, giá | `buyWeapon()`, `upgradeWeapon()`, `selectWeapon()`, `getUpgradeCost()`, `isMaxLevel()`, `isOwned()` |
| `StoryProgress.java` | Tiến trình cốt truyện: Lòng Dũng Cảm, lựa chọn thoại, thoại đã xem, kết thúc đã mở | `answer()`, `computeEnding()`, `hasSeen()`, `markSeen()`, `unlockEnding()`, `FINAL_CHOICE_ID` |
| `Settings.java` | Tùy chọn: độ khó, âm lượng nhạc và hiệu ứng (0..100) | `setDifficulty()`, `setMusicVolume()`, `setSfxVolume()` |
| `NotEnoughCoinException.java` | Ngoại lệ (checked) khi không đủ vàng mua/nâng cấp | `getRequired()`, `getCurrent()` |
| `Util.java` | Hàm phụ đọc `Properties` không ném lỗi (lớp `final`, chỉ dùng trong package) | `intOf()`, `strOf()`, `enumOf()`, `enumListOf()`, `intListOf()`, `join()` |

## 3. Quan hệ giữa các lớp

```text
SaveManager --load/save--> PlayerProfile (implements Saveable)
PlayerProfile chứa:  SkillTree | WeaponInventory | StoryProgress | Settings   (đều implements Saveable)
                     + clearedStages, clearedBosses, endlessBestWave, endlessBestScore
Util: dùng trong fromProperties/toProperties của mọi lớp Saveable
```

- `SaveManager` gọi `DataLoader.readPropertiesFile` / `writePropertiesFile` (thư mục `animation`) và lấy tên thư mục, tên file lưu từ `GameData.get().rules()`.
- `PlayerProfile.toProperties` gọi `toProperties` của các phần con với tiền tố `skill.`, `weapon.`, `story.`, `settings.`.
- Bên ngoài gọi vào: `Player.loadFrom/saveTo` (đọc/ghi level, EXP, vàng, lấy `SkillTree`, `WeaponInventory`); `ShopService` (trong `manager/`) gọi `WeaponInventory.buyWeapon/upgradeWeapon` rồi trừ vàng; `RewardSystem` gọi `markStageCleared`, `markBossCleared`, `recordEndless`; `GameManager` và `DialogueScreen` gọi `SaveManager` và `StoryProgress`.
- Phụ thuộc: `GameData`, `GameRules`, `SkillDef`, `WeaponDef` (thư mục `data/`) và các enum trong `type/`.

## 4. Luồng hoạt động chính (một lần lưu và một lần nạp)
Lưu:
1. `GameManager.saveNow()` (sau khi xong ván, mua đồ, đổi tùy chọn, thoát) gọi `SaveManager.save(profile)`.
2. `save()` tạo `Properties` rỗng, gọi `profile.toProperties(p, "")`.
3. `PlayerProfile.toProperties` ghi `version`, `level`, `exp`, `gold`, các tập `stage.cleared`, `boss.cleared`, kỷ lục `endless.*`, rồi gọi `toProperties` của từng phần con.
4. `DataLoader.writePropertiesFile` ghi ra `${user.home}/.ga_chien/save.properties` (ghi tệp tạm rồi đổi tên). Lỗi ghi thì `save()` trả `false` và đặt `getLastWarning()`, game vẫn chạy.

Nạp:
1. `new SaveManager()` chọn đường dẫn: `-Dgachien.save=...` nếu có, ngược lại `user.home` + `saveDir()` + `saveFile()`.
2. `load()`: chưa có file thì trả `PlayerProfile.createDefault()`.
3. Có file thì `readPropertiesFile`, rồi `profile.fromProperties(p, "")` đọc từng phần, giá trị sai được kẹp hoặc lấy mặc định qua `Util`.
4. Nếu có lỗi (`IOException` hoặc `RuntimeException`): đổi tên file hỏng thành `.bak`, tạo hồ sơ mới, đặt cảnh báo vào `getLastWarning()`.

Mua vũ khí (liên quan kho): `ShopService.buyWeapon` gọi `WeaponInventory.buyWeapon(t, gold)` (kiểm tra, trả về giá), rồi trừ vàng của hồ sơ bằng `spendGold`.

## 5. Cách dùng / mở rộng
- Thêm một trường cần lưu vào hồ sơ: khai báo trong `PlayerProfile` rồi thêm một dòng vào cả `toProperties` và `fromProperties` (dùng `Util.intOf`... để có giá trị mặc định); nếu là nhóm dữ liệu riêng thì tạo lớp mới `implements Saveable` và gọi với một tiền tố riêng.
- Thêm kỹ năng: thêm vào `type/SkillType.java` và `skills.csv`; `SkillTree` tự xử lý vì lặp theo `SkillType.values()`.
- Thêm vũ khí: thêm vào `type/WeaponType.java` và `weapons.csv`; `WeaponInventory` tự xử lý (cột `price` = 0 nghĩa là có sẵn).
- Đổi luật mở khóa: sửa `isStageUnlocked`, `isBossUnlocked`, `isEndlessUnlocked`, `isThunderCrowUnlocked` trong `PlayerProfile` hoặc giá trị trong `rules.properties`.
- Đổi luật chọn kết thúc: sửa `StoryProgress.computeEnding()` (ngưỡng `ending_forgive_min_courage` ở `rules.properties`).
- Đổi định dạng file lưu: tăng `SAVE_VERSION` (hiện chỉ ghi ra file, `fromProperties` chưa đọc lại để so sánh).

## 6. Lưu ý
- Điểm kỹ năng: nhận được = cấp người chơi / `skill_point_every_levels` (mặc định 3); còn lại = nhận được trừ đã dùng. Không có chức năng reset điểm. Số cấp tối đa mỗi kỹ năng lấy từ `skills.csv` (`maxRank()`).
- Giá nâng cấp vũ khí = `upgradeCostBase * (cấp hiện tại + 1)`; cấp tối đa = `max_weapon_upgrade_level` (10 trong `rules.properties`).
- `WeaponInventory.buyWeapon/upgradeWeapon` chỉ KIỂM TRA và TRẢ VỀ số vàng phải trừ, không tự trừ; nơi gọi (`ShopService`) mới trừ vàng. Kho cũng KHÔNG tạo đối tượng `Weapon`.
- `NotEnoughCoinException` là checked exception nên giao diện bắt buộc phải bắt. Mua vũ khí đã có hoặc nâng cấp khi đã tối đa/chưa sở hữu thì ném `IllegalStateException`.
- `PlayerProfile.spendGold` ném `IllegalArgumentException` nếu trừ quá số đang có.
- Mở khóa: màn n mở khi đã thắng màn n-1; boss thứ n mở khi đã thắng màn n (dùng `BossType.ordinal() + 1`); Vô tận mở khi `endlessUnlockedFromStart()` hoặc đã thắng màn 5; Quạ Sấm mở khi đã thắng màn `thunder_crow_unlock_after_stage` (mặc định 2).
- `StoryProgress.answer()` trả lời lại cùng câu hỏi sẽ hoàn lại điểm dũng cảm cũ nên không bị cộng dồn. Luật kết thúc trong chú thích code là ĐỀ XUẤT chờ nhóm chốt.
- `Util` là lớp `final`, không `public`, chỉ dùng trong package `gameobject.profile`.
- `WeaponInventory` luôn có `POPCORN` (kể cả sau `fromProperties`); `SkillTree` và `WeaponInventory` chỉ kẹp theo giá trị tối đa khi `GameData.get().isLoaded()`.
- File lưu mặc định: `${user.home}/.ga_chien/save.properties`; kiểm thử có thể đổi bằng `-Dgachien.save=...`. Có thêm bản `.bak` (khi file hỏng) và `.old` (khi gọi `backupToOld()`).
