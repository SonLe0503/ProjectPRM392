using AutoMapper;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using ProjectPRM392.DTO;
using ProjectPRM392.Models;

namespace ProjectPRM392.Controllers
{
    [ApiController]
    [Route("api/[controller]/[action]")]
    public class AuthController : Controller
    {
        private readonly ProjectPrm392Context _context;
        private readonly IWebHostEnvironment _env;
        private readonly IMapper _mapper;

        public AuthController(ProjectPrm392Context context, IMapper mapper, IWebHostEnvironment env)
        {
            _context = context;
            _mapper = mapper;
            _env = env;
        }

        [HttpPost]
        public IActionResult Register(RegisterRequest request)
        {
            if (_context.Users.Any(u => u.Email == request.Email))
            {
                return BadRequest("Email already exists");
            }
            string hashedPassword = BCrypt.Net.BCrypt.HashPassword(request.Password);
            var user = _mapper.Map<User>(request);
            user.PasswordHash = hashedPassword;
            _context.Users.Add(user);
            _context.SaveChanges();
            return Ok(new { message = "User registered successfully" });
        }

        [HttpPost]
        public IActionResult Login(LoginRequest request)
        {
            var user = _context.Users.FirstOrDefault(u => u.Email == request.Email);
            if (user == null)
            {
                return Unauthorized(new { message = "Email không tồn tại" });
            }

            bool verified = BCrypt.Net.BCrypt.Verify(request.Password, user.PasswordHash);
            if (!verified)
            {
                return Unauthorized(new { message = "Mật khẩu không đúng" });
            }

            // ✅ Không tạo và không xử lý JWT nữa
            return Ok(new
            {
                message = "Đăng nhập thành công",
                user = new
                {
                    user.UserId,
                    user.Email,
                    user.Role
                }
            });
        }
        [HttpGet]
        public IActionResult GetAllUsers()
        {
            var users = _context.Users.ToList();
            var userDtos = _mapper.Map<List<UserResponse>>(users);
            return Ok(userDtos);
        }
        [HttpGet]
        public IActionResult GetMyProfile()
        {
            var userId = int.Parse(User.FindFirst(System.Security.Claims.ClaimTypes.NameIdentifier).Value);
            var user = _context.Users.FirstOrDefault(u => u.UserId == userId);

            if (user == null)
                return NotFound(new { message = "Không tìm thấy người dùng" });

            var userDto = _mapper.Map<UserResponse>(user);
            return Ok(userDto);
        }
        [HttpDelete("{id}")]
        public IActionResult DeleteUser(int id)
        {
            var user = _context.Users.FirstOrDefault(u => u.UserId == id);
            if (user == null)
            {
                return NotFound(new { message = "Không tìm thấy người dùng" });
            }
            user.Status = "Deleted";
            _context.SaveChanges();
            return Ok(new { message = $"Xóa tài khoản người dùng thành công ID = {id}" });
        }
        [HttpPut("{id}")]
        public IActionResult UpdateUser(int id, [FromBody] UpdateUserRequest request)
        {
            var user = _context.Users.FirstOrDefault(u => u.UserId == id);
            if (user == null)
            {
                return NotFound(new { message = "Không tìm thấy người dùng" });
            }
            var currentUserId = int.Parse(User.FindFirst(System.Security.Claims.ClaimTypes.NameIdentifier).Value);
            var currentUserRole = User.FindFirst(System.Security.Claims.ClaimTypes.Role)?.Value;
            if (currentUserId != id && currentUserRole != "Admin")
            {
                return Forbid();
            }
            if (!string.IsNullOrEmpty(request.Email))
                user.Email = request.Email;

            if (!string.IsNullOrEmpty(request.PhoneNumber))
                user.PhoneNumber = request.PhoneNumber;

            // Nếu có password mới → mã hóa lại
            if (!string.IsNullOrEmpty(request.Password))
            {
                // Nếu là user thường → phải nhập mật khẩu cũ đúng
                if (currentUserRole != "Admin")
                {
                    if (string.IsNullOrEmpty(request.OldPassword))
                    {
                        return BadRequest(new { message = "Vui lòng nhập mật khẩu cũ để đổi mật khẩu" });
                    }

                    bool isOldPasswordCorrect = BCrypt.Net.BCrypt.Verify(request.OldPassword, user.PasswordHash);
                    if (!isOldPasswordCorrect)
                    {
                        return Unauthorized(new { message = "Mật khẩu cũ không đúng" });
                    }
                }

                // Hash mật khẩu mới
                user.PasswordHash = BCrypt.Net.BCrypt.HashPassword(request.Password);
            }

            // Chỉ Admin mới được phép đổi role
            if (currentUserRole == "Admin" && !string.IsNullOrEmpty(request.Role))
                user.Role = request.Role;

            _context.SaveChanges();

            var userDto = _mapper.Map<UpdateUserRequest>(user);
            return Ok(new { message = "Cập nhật thông tin thành công", user = userDto });
        }
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateAvatar(int id, IFormFile avatar)
        {
            if (avatar == null || avatar.Length == 0)
                return BadRequest("Vui lòng chọn ảnh để tải lên.");

            var user = await _context.Users.FindAsync(id);
            if (user == null)
                return NotFound("Không tìm thấy người dùng.");

            // 📁 Thư mục lưu ảnh: wwwroot/uploads/avatars
            string uploadFolder = Path.Combine(_env.WebRootPath, "uploads", "avatars");
            if (!Directory.Exists(uploadFolder))
            {
                Directory.CreateDirectory(uploadFolder);
            }

            // 📸 Tạo tên file duy nhất
            string fileName = $"{Guid.NewGuid()}{Path.GetExtension(avatar.FileName)}";
            string filePath = Path.Combine(uploadFolder, fileName);

            // 💾 Lưu file mới
            using (var stream = new FileStream(filePath, FileMode.Create))
            {
                await avatar.CopyToAsync(stream);
            }

            // 🗂️ Lưu đường dẫn tương đối (để truy cập từ web)
            user.Avatar = $"/uploads/avatars/{fileName}";
            _context.Entry(user).State = EntityState.Modified;
            await _context.SaveChangesAsync();

            return Ok(new
            {
                message = "Cập nhật avatar thành công!",
                avatarUrl = user.Avatar
            });
        }

    }
}
