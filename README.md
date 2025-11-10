# Pet Adoption System

Hệ thống nhận nuôi thú cưng với backend Spring Boot và Android app.

## Cấu trúc dự án

- `PetBackend/backendPetAdoption/` - Backend Spring Boot
- `app/` - Android Application

## Chức năng đã triển khai

### Backend (Spring Boot)
- ✅ Authentication (Login/Register)
- ✅ Pet CRUD operations
- ✅ Adoption Request management
- ✅ User management
- ✅ Admin functions
- ✅ Data initialization với dữ liệu mẫu

### Android App
- ✅ Login/Register/Logout
- ✅ Danh sách thú cưng với filter
- ✅ Chi tiết thú cưng
- ✅ API integration với Retrofit

## Cách chạy dự án

### Backend
1. Mở terminal trong thư mục `PetBackend/backendPetAdoption/`
2. Chạy lệnh: `./gradlew bootRun`
3. Backend sẽ chạy trên `http://localhost:8080`

### Android App
1. Mở Android Studio
2. Import project từ thư mục `app/`
3. Sync project với Gradle
4. Chạy trên emulator hoặc thiết bị thật

## Tài khoản demo

### Admin
- Email: `admin@petadoption.com`
- Password: `admin123`

### Shelter Manager
- Email: `shelter@petadoption.com`
- Password: `shelter123`

### User
- Email: `user@petadoption.com`
- Password: `user123`

## API Endpoints

### Authentication
- `POST /api/user/login` - Đăng nhập
- `POST /api/user/register` - Đăng ký

### Pets
- `GET /api/pets` - Lấy danh sách thú cưng
- `GET /api/pets/{id}` - Lấy chi tiết thú cưng
- `POST /api/pets` - Tạo thú cưng mới
- `PUT /api/pets/{id}` - Cập nhật thú cưng
- `DELETE /api/pets/{id}` - Xóa thú cưng
- `GET /api/pets/shelter/{shelterId}` - Lấy thú cưng theo shelter

### Adoption Requests
- `GET /api/adoption-requests` - Lấy danh sách yêu cầu nhận nuôi
- `POST /api/adoption-requests` - Tạo yêu cầu nhận nuôi
- `PUT /api/adoption-requests/{id}/approve` - Duyệt yêu cầu
- `PUT /api/adoption-requests/{id}/reject` - Từ chối yêu cầu

### Admin
- `GET /api/admin/users` - Lấy danh sách users
- `GET /api/admin/users/{id}` - Lấy chi tiết user
- `PUT /api/admin/users/{id}/status` - Cập nhật trạng thái user

## Database

Dự án sử dụng PostgreSQL. Cấu hình database trong `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/petadoption
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Lưu ý

- Đảm bảo PostgreSQL đã được cài đặt và chạy
- Cập nhật URL API trong Android app nếu backend chạy trên IP khác
- Dự án đã có dữ liệu mẫu được tự động tạo khi khởi động backend
