namespace ProjectPRM392.DTO
{
    public class UserResponse
    {
        public int UserId { get; set; }
        public string Email { get; set; }
        public string? PhoneNumber { get; set; }
        public string Role { get; set; }
        public DateTime? CreatedAt { get; set; }
        public string? Avatar { get; set; }
        public string? Status { get; set; }
    }
    public class UpdateUserRequest
    {
        public string? Email { get; set; }
        public string? PhoneNumber { get; set; }
        public string? Password { get; set; }
        public string? OldPassword { get; set; }
        public string? Role { get; set; }
    }
}
