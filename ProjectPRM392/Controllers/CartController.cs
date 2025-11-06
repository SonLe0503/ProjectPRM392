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
    public class CartController : Controller
    {
        private readonly ProjectPrm392Context _context;
        private readonly IMapper _mapper;
        public CartController(ProjectPrm392Context context, IMapper mapper)
        {
            _context = context;
            _mapper = mapper;
        }

        [HttpGet("{userId}")]
        public IActionResult GetCartByUser(int userId)
        {
            var carts = _context.Carts
                .Include(c => c.Product)
                .ThenInclude(p => p.Category)
                .Where(c => c.UserId == userId).ToList();
            var result = _mapper.Map<List<CartDTO>>(carts);
            return Ok(result);
        }

        [HttpPost]
        public IActionResult AddToCart([FromBody] AddToCartRequest request)
        {
            var user = _context.Users.FirstOrDefault(u => u.UserId == request.UserId);
            if (user == null)
                return NotFound(new { message = "Người dùng không tồn tại" });

            var product = _context.Products.FirstOrDefault(p => p.ProductId == request.ProductId);
            if (product == null)
                return NotFound(new { message = "Sản phẩm không tồn tại" });

            if (product.StockQuantity < request.Quantity)
                return BadRequest(new { message = "Số lượng trong kho không đủ" });

            var existingCartItem = _context.Carts
                .FirstOrDefault(c => c.UserId == request.UserId && c.ProductId == request.ProductId);

            if (existingCartItem != null)
            {
                existingCartItem.Quantity += request.Quantity;
            }
            else
            {
                var newCart = new Cart
                {
                    UserId = request.UserId,
                    ProductId = request.ProductId,
                    Quantity = request.Quantity
                };
                _context.Carts.Add(newCart);
            }

            _context.SaveChanges();

            var cart = _context.Carts
                .Include(c => c.Product)
                .FirstOrDefault(c => c.UserId == request.UserId && c.ProductId == request.ProductId);

            var result = _mapper.Map<CartDTO>(cart);
            return Ok(new { message = "Thêm sản phẩm vào giỏ hàng thành công", cart = result });
        }

        [HttpPut]
        public IActionResult UpdateCartQuantity([FromBody] UpdateCartQuantityRequest request)
        {
            var cartItem = _context.Carts
                .Include(c => c.Product)
                .FirstOrDefault(c => c.CartId == request.CartId);

            if (cartItem == null)
                return NotFound(new { message = "Không tìm thấy sản phẩm trong giỏ hàng" });

            if (request.Quantity <= 0)
                return BadRequest(new { message = "Số lượng không hợp lệ" });

            if (cartItem.Product.StockQuantity < request.Quantity)
                return BadRequest(new { message = "Số lượng trong kho không đủ" });

            cartItem.Quantity = request.Quantity;
            _context.SaveChanges();

            var result = _mapper.Map<CartDTO>(cartItem);
            return Ok(new { message = "Cập nhật số lượng thành công", cart = result });
        }
        [HttpDelete("{cartId}")]
        public IActionResult RemoveFromCart(int cartId)
        {
            var cartItem = _context.Carts
                .Include(c => c.Product)
                .FirstOrDefault(c => c.CartId == cartId);

            if (cartItem == null)
                return NotFound(new { message = "Không tìm thấy sản phẩm trong giỏ hàng" });

            _context.Carts.Remove(cartItem);
            _context.SaveChanges();

            var result = _mapper.Map<CartDTO>(cartItem);
            return Ok(new { message = "Đã xóa sản phẩm khỏi giỏ hàng", removedItem = result });
        }

        // 🧹 5. Xóa toàn bộ giỏ hàng của người dùng
        [HttpDelete("{userId}")]
        public IActionResult ClearCart(int userId)
        {
            var carts = _context.Carts
                .Where(c => c.UserId == userId)
                .ToList();

            if (!carts.Any())
                return NotFound(new { message = "Giỏ hàng đã trống" });

            _context.Carts.RemoveRange(carts);
            _context.SaveChanges();

            return Ok(new { message = "Đã xóa toàn bộ giỏ hàng" });
        }
    }
}
