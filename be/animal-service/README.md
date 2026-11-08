# SafePaws animal-service

Service Spring Boot 3.5 / Java 21 cho 4 màn hình quản lý hồ sơ động vật trong tài liệu: danh sách, thêm, sửa, xác nhận xóa. Dùng Spring Data JPA, PostgreSQL và tên bảng/cột của `dtb (1).txt`.

## Kiến trúc đồng nhất với auth-service

Package gốc `com.zippy.animal`, theo quy ước `com.zippy.auth` của auth-service:

```text
com.zippy.animal
├── base                  ApiResponse
├── config                AnimalProperties, SecurityConfig, OpenApiConfig
├── constant              UrlConstants, SecurityConstants, AnimalConstants, AnimalMessages
├── controller            AnimalController, ImageController
├── domain
│   ├── dto/request       AnimalRequest
│   ├── dto/response      AnimalResponse, PageResponse, DeletionResponse
│   ├── entity            Animal
│   └── enums             DeletionAction
├── exception             AppException, ErrorCode, GlobalExceptionHandler
├── filter                AuthAuthenticationFilter
├── repository            AnimalRepository extends JpaRepository<Animal, String>
├── security              AuthClient, RestAuthenticationEntryPoint, RestAccessDeniedHandler
├── service               AnimalService, ImageStorageService (interfaces)
│   └── impl              AnimalServiceImpl, LocalImageStorageService
└── util                  BearerTokenUtils, ImageReferences
```

Luồng chính: Controller nhận DTO đã validate → interface Service → ServiceImpl xử lý nghiệp vụ và transaction → JpaRepository đọc/ghi entity → DTO response. Controller chỉ phụ thuộc interface service. Entity và DTO tách riêng; repository không phụ thuộc DTO hoặc service. Các lớp dùng constructor injection/Lombok như auth-service.

`ApiResponse`, `AppException(ErrorCode)`, global exception handler, filter và security handlers theo cùng mẫu auth-service. Cấu hình bind vào `AnimalProperties`, có profile `local`/`prod`, `ddl-auto=validate`, `open-in-view=false`; schema được áp dụng bằng SQL tường minh. Repository dùng native query cho tìm kiếm và kiểm tra các bảng liên quan; khóa `FOR UPDATE` được giữ để bảo vệ dữ liệu khi xóa.

Entity `Animal` ánh xạ trực tiếp schema `DONG_VAT`, có mã VARCHAR(10) và không có các cột audit của auth. Vì vậy entity không kế thừa `BaseEntity` UUID/createdAt/updatedAt của auth-service. API, mã hồ sơ, dữ liệu và cơ chế xác thực từ auth giữ nguyên.

## Chạy local

1. Chuẩn bị database nghiệp vụ PostgreSQL. Nếu đã có các bảng từ file SQL cung cấp, giữ nguyên dữ liệu. Với database mới, chạy `src/main/resources/db/schema/V0__business_schema.sql` để tạo cấu trúc; file này chỉ có DDL, không chứa lệnh DROP hoặc dữ liệu tài khoản mẫu.
2. Chạy `src/main/resources/db/schema/V1__animal_service.sql` trên database nghiệp vụ để thêm sequence sinh mã và index. Script có transaction, chạy lại được và không xóa hồ sơ.
3. Trên database của **auth-service**, chạy `../auth-service/src/main/resources/db/schema/V4__hpa_staff_role.sql`, rồi cấp `ROLE_HPA_STAFF` cho tài khoản nhân viên đã được xác nhận. Khởi động phiên bản auth-service có endpoint `/api/auth/permissions` đi kèm thay đổi này.
4. Trong thư mục `animal-service`, sao chép `.env.example` thành `.env`, điền thông tin kết nối. JDBC cần tài khoản DB có quyền đọc/ghi bảng nghiệp vụ và sử dụng sequence. Với Supabase, dùng kết nối PostgreSQL phía backend; service không sử dụng anon key hoặc JWT Supabase.
5. Chạy `mvn spring-boot:run`. Mặc định API ở `http://localhost:8081`, Swagger ở `http://localhost:8081/swagger-ui/index.html`.

Ví dụ cấp quyền trong **auth database** (thay email bằng nhân viên thực tế):

```sql
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u CROSS JOIN roles r
WHERE u.email = 'staff@example.com' AND r.name = 'ROLE_HPA_STAFF'
ON CONFLICT DO NOTHING;
```

Auth hiện tại dùng `users/roles/user_roles`; `TAI_KHOAN.Quyen = 'NhanVienHPA'` trong database nghiệp vụ không tự cấp quyền ở auth. Đăng ký công khai vẫn không cấp vai trò nhân viên. `ROLE_ADMIN` và `ROLE_SELLER` không tự được quyền quản lý hồ sơ động vật.

Mỗi request quản lý gửi `Authorization: Bearer <accessToken>` nhận từ auth-service. Animal-service gọi `/api/auth/permissions` để kiểm tra phiên đăng nhập và quyền hiện tại. Vì vậy token hết hạn, đã đăng xuất, đã đổi mật khẩu hoặc bị thu hồi vai trò đều không tiếp tục có quyền quản lý. Auth không khả dụng trả 503, không bỏ qua kiểm tra quyền. Triển khai production nên dùng mạng nội bộ tin cậy/HTTPS giữa hai service.

## API

Tất cả endpoint dưới đây yêu cầu `ROLE_HPA_STAFF`, kể cả đọc danh sách và đọc ảnh quản lý.

| Method | Endpoint | Công dụng |
| --- | --- | --- |
| GET | `/api/animals` | Danh sách, tìm kiếm, lọc, phân trang |
| GET | `/api/animals/{id}` | Chi tiết, nạp dữ liệu màn hình sửa |
| POST | `/api/animals` | Tạo hồ sơ; mã tự sinh; trả 201 và Location |
| PUT | `/api/animals/{id}` | Thay thế các trường chỉnh sửa của hồ sơ đã có |
| GET | `/api/animals/{id}/deletion-preview` | Tên, mã và hành động dự kiến để hiển thị xác nhận |
| DELETE | `/api/animals/{id}?confirmed=true` | Kiểm tra lại liên kết rồi xóa hoặc lưu trữ |
| POST | `/api/animals/images` | Multipart `files`, từ 1 đến 5 ảnh JPG/PNG |
| GET | `/api/animals/images/{name}` | Đọc ảnh đã tải lên |

Query danh sách:

- `q`: tìm chuỗi không phân biệt hoa/thường theo mã, tên, giống, loài. `%` và `_` được hiểu là ký tự tìm kiếm, không phải wildcard SQL. Dấu tiếng Việt vẫn có ý nghĩa khi tìm chuỗi.
- `loai`: `Cho`, `Meo`, `Khac` hoặc `Chó`, `Mèo`, `Khác`.
- `trangThaiNhanNuoi`: lọc đúng giá trị lưu trong DB, ví dụ `Chua nhan nuoi`.
- `page`: bắt đầu từ 0; `size`: mặc định 20, tối đa 100 để giới hạn tải API.
- `includeArchived`: mặc định false. Bật true để bao gồm hồ sơ đã lưu trữ.

Danh sách sắp theo ngày tiếp nhận giảm dần, ngày trống ở cuối, sau đó theo mã tăng dần. Response giữ envelope giống auth-service:

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "content": [],
    "page": 0,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0
  }
}
```

Body POST/PUT mẫu:

```json
{
  "maYeuCau": null,
  "ten": "Milo",
  "loai": "Cho",
  "giong": "Chó cỏ",
  "gioiTinh": "Duc",
  "tuoi": "Khoảng 1 tuổi",
  "mauSac": "Vàng trắng",
  "canNang": 8.50,
  "ngayTiepNhan": "2026-09-10",
  "nguonTiepNhan": "Cứu hộ",
  "tinhTrangSucKhoe": "Đang hồi phục",
  "thanThienVoiNguoi": true,
  "thanThienVoiCho": true,
  "thanThienVoiMeo": null,
  "trangThaiNhanNuoi": "Chua nhan nuoi",
  "hinhAnh": ["https://example.com/milo.jpg"],
  "tinhTrangHoSo": "Dang cap nhat"
}
```

`loai` bắt buộc. Các giới hạn độ dài, cân nặng không âm và tối đa 4 chữ số nguyên/2 chữ số thập phân lấy từ schema gốc. Giới tính nhận `Duc/Cai/Chua ro` hoặc `Đực/Cái/Chưa rõ`. Loài và giới tính được chuẩn hóa về giá trị không dấu như dữ liệu mẫu. Trạng thái nhận nuôi và nguồn tiếp nhận giữ dạng text vì tài liệu không cung cấp tập trạng thái đầy đủ; không tự thêm enum hoặc luồng chuyển trạng thái.

Không gửi `maDongVat` trong body. Service sinh mã `DV` + 8 chữ số bằng sequence, tương thích cột VARCHAR(10); sequence được đặt sau mã số lớn nhất đã có, kể cả mã cũ `DV001`. Mã đã dùng không được tái sử dụng khi xóa. `maYeuCau`, nếu có, phải tồn tại.

PUT là thay thế đầy đủ: gửi lại các giá trị muốn giữ. Trường tùy chọn bị bỏ qua được đặt null; ảnh bị bỏ qua thành mảng rỗng; trạng thái null dùng mặc định của schema. Boolean null nghĩa là chưa có đánh giá, khác với false. Nút Hủy của giao diện không gọi API ghi dữ liệu.

## Ảnh

Upload bằng multipart `files`, nhận mảng URL tương đối rồi đưa vào `hinhAnh` khi POST/PUT hồ sơ. File được kiểm tra nội dung thực tế bằng ImageIO, chỉ nhận JPEG/PNG; tên lưu do server sinh. Mỗi hồ sơ tối đa 5 tham chiếu ảnh. Các URL HTTP(S) có sẵn, bao gồm URL Google Drive trong dữ liệu mẫu, vẫn được chấp nhận; backend không tải hoặc kiểm chứng nội dung của URL bên ngoài.

`DONG_VAT.HinhAnh` vẫn là TEXT: bản ghi mới lưu JSON array, bản ghi cũ chứa một URL vẫn đọc thành mảng một phần tử. Consumer đọc trực tiếp cột này cần hỗ trợ cả hai định dạng.

Ảnh lưu tại `ANIMAL_UPLOAD_DIRECTORY` (mặc định `./uploads`). Khi chạy container cần mount volume bền vững tại `/app/uploads`; khi chạy nhiều replica cần dùng chung storage. Giới hạn kỹ thuật mặc định: 10 MB/file, 50 MB/request, 25 triệu pixel/ảnh. Có thể cấu hình bằng `MAX_IMAGE_SIZE`, `MAX_UPLOAD_SIZE`, `animal.max-image-pixels`.

GET ảnh cũng cần Bearer token: frontend dùng fetch + blob URL để hiển thị. File đã upload nhưng người dùng hủy form chưa được tự thu gom; việc xóa/thay ảnh hồ sơ chỉ thay tham chiếu, không xóa file dùng chung. Cần quy trình thu gom file không còn được tham chiếu khi vận hành lâu dài.

## Xóa và lưu trữ

DELETE yêu cầu `confirmed=true`. Trong transaction, service khóa dòng hồ sơ bằng `FOR UPDATE`, kiểm tra lại dữ liệu liên quan, rồi thực hiện:

- Không có liên kết cần giữ: xóa cứng, `data.action = "DELETED"`.
- Có sổ sức khỏe, foster, đơn nhận nuôi, bàn giao, theo dõi sau nhận nuôi, phiếu chăm sóc hoặc lịch sử `LoaiDoiTuong = 'DONG_VAT'`: giữ toàn bộ dữ liệu, đặt `TinhTrangHoSo = 'Luu tru'`, `data.action = "ARCHIVED"`.

`Luu tru` là giá trị lưu trữ dùng cho service này do tài liệu chưa quy định mã trạng thái. Hồ sơ lưu trữ không nằm trong danh sách mặc định, vẫn xem chi tiết được, không sửa hoặc chuyển thành xóa cứng qua API này. Chưa có chức năng khôi phục trong phạm vi 4 màn hình. Liên kết nguồn `MaYeuCau` không tự ngăn xóa vì xóa động vật không xóa yêu cầu cứu hộ.

Preview chỉ cho biết hành động dự kiến; quyết định cuối được tính lại khi DELETE. PostgreSQL foreign key và khóa dòng bảo vệ các bảng phụ thuộc kể cả khi có yêu cầu ghi đồng thời. `LICH_SU` là liên kết đa hình không có FK trong schema gốc: service khác ghi lịch sử động vật cần khóa/kiểm tra hồ sơ trong cùng transaction để tránh tạo lịch sử mồ côi.

## Lỗi và kiểm thử

HTTP 400: dữ liệu, phân trang, ảnh không hợp lệ hoặc chưa xác nhận xóa; 401: chưa đăng nhập/token không hợp lệ; 403: thiếu vai trò HPA; 404: không có hồ sơ/ảnh; 409: hồ sơ đã lưu trữ hoặc xung đột ràng buộc; 413: upload vượt giới hạn; 503: DB/auth/storage không khả dụng. Body có `success=false`, `errorCode`; UI tự ánh xạ câu chữ thông báo vì tài liệu chưa quy định nội dung cụ thể. API không trả chi tiết kết nối hoặc câu SQL.

```sh
mvn verify
```

Kiểm thử mặc định dùng H2 PostgreSQL mode, không cần DB/Redis/auth đang chạy. Có kiểm thử HTTP riêng cho AuthClient và kiểm thử CRUD, tìm kiếm, phân trang, validation, mọi loại dữ liệu cần giữ, upload ảnh và quyền truy cập.

Để chạy cùng bộ kiểm thử API trên **PostgreSQL dành riêng cho test**, đặt `TEST_DB_URL`, `TEST_DB_USERNAME`, `TEST_DB_PASSWORD` rồi chạy `mvn test`. Bộ test tạo schema và xóa dữ liệu các bảng nghiệp vụ trước từng ca; chỉ trỏ vào database test trống. Chạy riêng script V1 trên database test để kiểm tra migration PostgreSQL/sequence.

Phần auth bổ sung kiểm thử `/api/auth/permissions`: vai trò hiện tại, thu hồi vai trò, và từ chối phiên đã logout. Chạy từ thư mục auth-service: `mvn -Dtest=AuthenticationTest,JwtServiceTest test`.
