# animation — Nạp ảnh, hoạt ảnh sprite, âm thanh, nền cuộn và bộ đọc dữ liệu thô

## 1. Mục đích

Thư mục lo mọi thứ về **hình và tiếng** ở mức thấp: đọc tài nguyên từ `res/`, cắt sprite sheet thành khung hình, chạy hoạt ảnh (đổi khung theo thời gian), phát âm thanh, vẽ nền cuộn, và chạy chuỗi bước nạp ở màn Loading.
Nó **không biết gì về luật chơi**: `DataLoader` chỉ trả chuỗi, việc biến dữ liệu thành đối tượng game do `gameobject/data/` làm. Hiệu ứng tạm thời (nổ, chữ bay, rung màn) nằm ở [`fx/`](fx/README.md).

<table>
  <tr>
    <td align="center" width="50%"><img src="../../docs/images/sprite-sheet.png" alt="Sprite sheet" /><br><b>Sprite sheet</b><br>9 khung mỗi hàng; <code>animations.csv</code> khai báo số khung, kích thước khung, độ trễ</td>
    <td align="center" width="50%"><img src="../../docs/images/backgrounds.png" alt="Nền" /><br><b>Nền (backgrounds.csv)</b><br>5 màn, Vô Tận, Menu; chế độ <code>static</code>, <code>cover</code>, <code>loop_vertical</code></td>
  </tr>
</table>

## 2. Danh sách file

| File | Vai trò |
|---|---|
| `Animation.java`, `Animator.java` | Một chuỗi khung hình (đếm frame game để đổi khung); bộ phát hoạt ảnh của **một** đối tượng, nhiều animation theo tên |
| `AssetLoader.java` | Nạp và xử lý sprite một lần rồi cache: cắt sheet, trim, xoay, scale |
| `SpriteCatalog.java`, `SpriteDef.java` | Danh mục sprite nạp từ `animations.csv`; mỗi dòng là một `SpriteDef` |
| `BackgroundDef.java`, `ScrollingBackground.java` | Dòng `backgrounds.csv`; vẽ nền theo chế độ khai báo, `loop_vertical` cuộn dọc lặp liền mạch |
| `AudioManager.java` | Âm thanh (Singleton): nạp `audio.csv`, phát hiệu ứng và nhạc nền |
| `GameConfig.java` | Hằng số chung: màn hình 1000×600, `FPS = 80`, đường dẫn `res/` |
| `DataLoader.java` | Đọc/ghi file dữ liệu thô (CSV, properties, văn bản; UTF-8) |
| `LoadingTask.java`, `LoadingStep.java` | Chuỗi bước nạp ở màn Loading, mỗi frame chạy một bước |
| `fx/` | Hiệu ứng hình ảnh ngắn |

## 3. Quan hệ giữa các lớp

```mermaid
flowchart LR
    CSV["animations.csv"] -->|"SpriteCatalog.loadAll"| SD["SpriteDef<br/>id, file, khung, độ trễ"]
    SD --> AL["AssetLoader.loadSprite<br/>cắt sheet, trim, xoay,<br/>scale, cache"]
    AL --> AN["Animator.forSprite(id)<br/>Animation 'default'"]
    AN --> GO["GameObject.animator<br/>update, draw"]
    BG["backgrounds.csv"] --> SB["ScrollingBackground"]
    AU["audio.csv"] --> AM["AudioManager"]
```

* Mỗi đối tượng có `Animator` riêng (bộ đếm khung riêng), nhưng ảnh khung dùng chung bộ nhớ đệm của `AssetLoader`.
* `DataLoader` được nhiều nơi dùng: `SpriteCatalog`, `AudioManager`, `BackgroundDef`, `GameDataLoader`, `SaveManager`; `GameConfig` được cả dự án dùng.

## 4. Luồng hoạt động chính

**Nạp và hiện sprite của một quái:**
1. Loading chạy `LoadingTask` mỗi frame một bước, gồm `SpriteCatalog.loadAll()` và các lần `AssetLoader.preloadPart(i, n)` nạp trước sprite theo từng phần.
2. `loadSprite(id)`: (a) cắt sheet theo `frame_w × frame_h`; (b) trim viền trong suốt bằng **hộp bao chung** của mọi khung nên không bị giật; (c) xoay nếu ảnh quay `left`; (d) scale về `target_w × target_h` giữ tỉ lệ; rồi cache. Thiếu file thì dùng ô hồng-đen, ghi cảnh báo một lần, game không lỗi.
3. Khi tạo quái, `Animator.forSprite(def.sprite())` cho animation `"default"`; mỗi frame `Enemy.update()` gọi `animator.update()`, `Animation.update()` tăng bộ đếm và đổi khung khi đủ `frameDelay` (hết khung thì quay về 0 nếu `loop`, không thì dừng ở khung cuối).
4. Khi vẽ, `drawSprite` lấy `getCurrentFrame()`; thiếu sprite thì vẽ hình dự phòng.

**Âm thanh:** `AudioManager.load()` đọc `audio.csv` và nạp WAV; mọi âm đang phát được trộn vào **một** luồng đầu ra riêng nên không vướng giới hạn số line của hệ điều hành; nhạc lặp liền mạch, đổi nhạc có chuyển dần. Các màn chỉ gọi `play(id)` hoặc `playMusic(id)`.

## 5. Cách dùng / mở rộng
* **Sprite mới:** đặt ảnh vào `res/sprites/...`, thêm dòng vào `animations.csv`, dùng `Animator.forSprite("id")`. **Tốc độ hoạt ảnh:** sửa cột `delay` (số frame giữa hai khung; 0 là ảnh tĩnh).
* **Âm thanh mới:** thêm WAV (PCM 16-bit, mono, 22050 Hz; `tools/make_sounds.py` tạo đúng định dạng) và một dòng `audio.csv`, rồi `AudioManager.get().play("id")`.
* **Nền mới:** thêm dòng `backgrounds.csv`. **Bước nạp mới:** `loadingTask.add("nhãn", () -> ...)`.

## 6. Lưu ý
* Thời gian tính bằng **frame** (80 FPS); `GameConfig.secondsToFrames` để đổi từ giây.
* `DataLoader` **ưu tiên đọc từ thư mục `res/` trên đĩa**, không có mới thử trong classpath (khi đóng gói jar); đổi đường dẫn bằng `-Dgachien.res=...`.
* `AssetLoader` có cache tĩnh (`clearCache()` để nạp lại). `Animator.play(name)` ném `IllegalArgumentException` nếu không có animation đó; gọi lại đúng animation đang chạy thì không reset. `randomizePhase` đặt khung bắt đầu ngẫu nhiên để quái cùng loại không nhấp nháy đồng bộ.
* Đạn của quái và boss tạm dùng sprite đạn của người chơi nhuộm đỏ (`forSpriteTintedRed`) cho tới khi có ảnh riêng.
