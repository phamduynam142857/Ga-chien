# animation — Nạp ảnh, hoạt ảnh sprite, âm thanh, nền cuộn và bộ đọc dữ liệu thô

## 1. Mục đích

Thư mục này lo mọi thứ liên quan tới **hình và tiếng** của game ở mức thấp: đọc file tài nguyên từ `res/`, cắt sprite sheet thành các khung hình, chạy hoạt ảnh (đổi khung theo thời gian), phát âm thanh, vẽ nền cuộn, và chạy chuỗi bước nạp ở màn Loading.
Nó **không biết gì về luật chơi**: `DataLoader` chỉ trả chuỗi, còn việc biến dữ liệu thành đối tượng game do `gameobject/data/` làm. Hiệu ứng hình ảnh tạm thời (nổ, chữ bay, rung màn) nằm ở thư mục con `fx/` (xem `fx/README.md`).

## 2. Danh sách file

| File | Vai trò | Lớp/hàm chính |
|---|---|---|
| `Animation.java` | Một chuỗi khung hình; đếm frame game để đổi khung | `update()`, `getCurrentFrame()`, `reset()`, `isFinished()`, `setFrameIndex()` |
| `Animator.java` | Bộ phát hoạt ảnh của MỘT đối tượng, quản lý nhiều animation theo tên | `addAnimation`, `play(name)`, `update()`, `draw()`, `forSprite(id)`, `forSpriteTintedRed(id)`, `randomizePhase` |
| `AssetLoader.java` | Nạp và xử lý sprite một lần rồi lưu cache (cắt sheet, trim, xoay, scale) | `loadSprite(id)`, `loadSpriteTintedRed`, `loadImage(path)`, `preloadPart`, `clearCache` |
| `SpriteCatalog.java` | Danh mục mọi sprite, nạp từ `res/data/animations.csv` | `loadAll()`, `get(id)`, `has(id)`, `ids()` |
| `SpriteDef.java` | Một dòng `animations.csv`: file, số khung, kích thước khung, độ trễ, loop, trim, kích thước hiển thị | record `SpriteDef` |
| `BackgroundDef.java` | Một dòng `backgrounds.csv`: ảnh nền và chế độ vẽ (`static`, `cover`, `loop_vertical`) | `BackgroundDef` |
| `ScrollingBackground.java` | Vẽ nền theo chế độ khai báo; nền `loop_vertical` cuộn dọc lặp liền mạch | `update()`, `render(Graphics)` |
| `AudioManager.java` | Âm thanh (Singleton): nạp `audio.csv`, phát hiệu ứng và nhạc nền | `get()`, `load()`, `play(id)`, `playMusic(id)`, `setVolumes` |
| `GameConfig.java` | Hằng số chung: kích thước màn hình 1000x600, `FPS = 80`, đường dẫn `res/` | `SCREEN_WIDTH`, `SCREEN_HEIGHT`, `FPS`, `resPath`, `secondsToFrames` |
| `DataLoader.java` | Đọc/ghi file dữ liệu thô (CSV, properties, văn bản; UTF-8) | `open`, `readLines`, `readCsv`, `readProperties`, `writePropertiesFile` |
| `LoadingTask.java` | Chuỗi các bước nạp, chạy mỗi frame một bước | `add(label, body)`, `runNextStep()`, `getProgress()`, `getError()` |
| `LoadingStep.java` | Một bước nạp (giao diện): chạy và có nhãn hiển thị | `run()`, `label()` |
| `fx/` | Hiệu ứng hình ảnh ngắn | xem `fx/README.md` |

## 3. Quan hệ giữa các lớp

```
res/data/animations.csv --SpriteCatalog.loadAll()--> SpriteDef (id -> file, khung, độ trễ...)
                                                          |
AssetLoader.loadSprite(id): đọc ảnh -> cắt sheet -> trim -> xoay -> scale -> BufferedImage[] (cache)
                                                          |
Animator.forSprite(id): new Animation(frames, delay, loop) tên "default"
                                                          |
GameObject.animator ---update()/draw()---> đối tượng vẽ sprite   (Enemy, Boss, Item, Player...)
```

- Mỗi **đối tượng có `Animator` riêng** (bộ đếm khung riêng), nhưng các ảnh khung dùng chung bộ nhớ đệm của `AssetLoader`.
- `DataLoader` được nhiều nơi dùng: `SpriteCatalog`, `AudioManager`, `BackgroundDef`, `gameobject/data/GameDataLoader`, `gameobject/profile/SaveManager`.
- `GameConfig` được cả dự án dùng chung (kích thước màn hình, FPS).

## 4. Luồng hoạt động chính

**Nạp và hiện sprite của một quái:**
1. Màn Loading chạy `LoadingTask`: mỗi frame một bước (`runNextStep`), trong đó có `SpriteCatalog.loadAll()` và các lần `AssetLoader.preloadPart(i, n)` để nạp trước toàn bộ sprite theo từng phần.
2. `AssetLoader.loadSprite(id)` cho mỗi sprite: (a) cắt sheet theo `frame_w x frame_h`; (b) trim: cắt viền trong suốt bằng hộp bao chung của mọi khung nên các khung không bị giật; (c) xoay nếu ảnh quay `left`; (d) scale về `target_w x target_h` giữ tỉ lệ. Kết quả được cache. Thiếu file thì dùng ô hồng-đen và ghi cảnh báo một lần, game không lỗi.
3. Khi tạo quái, `Enemy` gọi `Animator.forSprite(def.sprite())` để có một `Animator` với animation `"default"`.
4. Mỗi frame, `Enemy.update()` gọi `updateAnimation()`, tức `animator.update()`, rồi `Animation.update()` tăng bộ đếm và đổi khung khi đủ `frameDelay`.
5. Khi vẽ, `drawSprite` lấy khung hiện tại bằng `getCurrentFrame()` và vẽ; thiếu sprite thì vẽ hình dự phòng.

**Hoạt ảnh đổi khung** (`Animation.update()`): nếu đã `finished`, chỉ có một khung, hoặc `frameDelay <= 0` (ảnh tĩnh) thì không làm gì; ngược lại tăng `timer`, đủ `frameDelay` thì về 0, tăng `index`; hết khung thì quay về 0 nếu `loop`, nếu không thì dừng ở khung cuối và `finished = true`.

**Âm thanh:** `AudioManager.load()` đọc `audio.csv` và nạp các file WAV; mọi âm đang phát được trộn vào **một** luồng đầu ra riêng, nên không vướng giới hạn số line của hệ điều hành; nhạc lặp liền mạch và đổi nhạc có chuyển dần. Các màn chỉ cần gọi `play(id)` hoặc `playMusic(id)`.

## 5. Cách dùng / mở rộng

- **Thêm sprite mới:** đặt ảnh vào `res/sprites/...`, thêm một dòng vào `res/data/animations.csv` (id, file, số khung, kích thước khung, độ trễ, loop, trim, kích thước hiển thị, ...). Trong code dùng `Animator.forSprite("id")`.
- **Đổi tốc độ hoạt ảnh:** sửa cột `delay` (số frame game giữa hai khung; 0 là ảnh tĩnh).
- **Thêm âm thanh:** thêm file WAV (PCM 16-bit, mono, 22050 Hz; `tools/make_sounds.py` tạo đúng định dạng) và một dòng vào `audio.csv`, rồi gọi `AudioManager.get().play("id")`.
- **Thêm nền:** thêm dòng vào `backgrounds.csv` (`mode`: `static`, `cover` hoặc `loop_vertical`).
- **Thêm bước nạp ở màn Loading:** `loadingTask.add("nhãn", () -> ...)`.

## 6. Lưu ý

- Thời gian trong game tính bằng **frame** (80 FPS), không phải giây; `GameConfig.secondsToFrames` để đổi.
- `DataLoader` **ưu tiên đọc từ thư mục `res/` trên đĩa**, không có mới thử trong classpath (khi đóng gói jar). Đường dẫn `res` đổi được bằng `-Dgachien.res=...`.
- `AssetLoader` có cache tĩnh; gọi `clearCache()` nếu cần nạp lại ảnh.
- `Animator.play(name)` ném `IllegalArgumentException` nếu không có animation tên đó; gọi lại đúng animation đang chạy thì không reset.
- Đạn của quái và boss dùng tạm sprite đạn của người chơi nhuộm đỏ (`forSpriteTintedRed`) cho tới khi có ảnh riêng.
- `randomizePhase` đặt khung bắt đầu ngẫu nhiên để các quái cùng loại không nhấp nháy đồng bộ.
