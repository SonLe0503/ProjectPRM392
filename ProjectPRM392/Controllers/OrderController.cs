using AutoMapper;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using ProjectPRM392.DTO;
using ProjectPRM392.Models;

namespace ProjectPRM392.Controllers
{
    [ApiController]
    [Route("api/[controller]/[action]")]
    public class OrderController : Controller
    {
        private readonly ProjectPrm392Context _context;
        private readonly IMapper _mapper;

        public OrderController(ProjectPrm392Context context, IMapper mapper)
        {
            _context = context;
            _mapper = mapper;
        }

        [HttpGet]
        public IActionResult GetAllOrders()
        {
            var orders = _context.Orders.Include(o => o.OrderDetails).ThenInclude(od => od.Product).ToList();
            var result = _mapper.Map<List<OrderDTO>>(orders);
            return Ok(result);
        }
        [HttpGet("{userId}")]
        public IActionResult GetOrdersByUser(int userId)
        {
            var orders = _context.Orders.Include(o => o.OrderDetails)
                .ThenInclude(od => od.Product).Where(o => o.UserId == userId)
                .ToList();
            var result = _mapper.Map<List<OrderDTO>>(orders);
            return Ok(result);
        }
        [HttpPost]
        public IActionResult CreateOrder([FromBody] CreateOrderDTO dto)
        {
            if (dto == null || dto.OrderDetails == null || dto.OrderDetails.Count == 0)
            {
                return BadRequest("Đơn hàng không hợp lệ.");
            }

            // Map DTO -> Order entity
            var order = _mapper.Map<Order>(dto);
            order.OrderDate = DateTime.Now;

            decimal total = 0;

            foreach (var detail in order.OrderDetails)
            {
                var product = _context.Products.FirstOrDefault(p => p.ProductId == detail.ProductId);
                if (product == null)
                    return BadRequest($"Không tìm thấy sản phẩm ID {detail.ProductId}");

                detail.UnitPrice = product.Price; // ✅ cập nhật đúng giá sản phẩm
                total += detail.UnitPrice * detail.Quantity;
            }

            order.TotalAmount = total; // ✅ ghi vào TotalAmount (trong model Order)

            _context.Orders.Add(order);
            _context.SaveChanges();

            // Lấy lại đơn hàng có thông tin Product để trả về DTO
            var savedOrder = _context.Orders
                .Include(o => o.OrderDetails)
                .ThenInclude(od => od.Product)
                .FirstOrDefault(o => o.OrderId == order.OrderId);

            var result = _mapper.Map<OrderDTO>(savedOrder);
            return Ok(result);
        }

        [HttpPatch("{orderId}")]
        public IActionResult UpdateOrderStatus(int orderId, [FromBody] UpdateOrderStatusDTO dto)
        {
            var order = _context.Orders
                .Include(o => o.OrderDetails)
                .ThenInclude(od => od.Product)
                .FirstOrDefault(o => o.OrderId == orderId);

            if (order == null)
                return NotFound(new { message = "Không tìm thấy đơn hàng." });

            if (string.IsNullOrEmpty(dto.Status))
                return BadRequest(new { message = "Trạng thái không hợp lệ." });

            // ✅ Nếu chuyển sang "Đã thanh toán" và trước đó chưa trừ hàng
            if (dto.Status == "Paid" && order.Status != "Paid")
            {
                foreach (var detail in order.OrderDetails)
                {
                    var product = detail.Product;
                    if (product == null)
                        return BadRequest(new { message = $"Không tìm thấy sản phẩm có ID {detail.ProductId}." });

                    if (product.StockQuantity < detail.Quantity)
                        return BadRequest(new { message = $"Sản phẩm '{product.Name}' không đủ hàng. Hiện còn {product.StockQuantity}." });
                    product.StockQuantity -= detail.Quantity;
                }
            }

            order.Status = dto.Status;
            _context.SaveChanges();

            return Ok(new
            {
                message = $"Cập nhật trạng thái đơn hàng #{orderId} thành công.",
                newStatus = order.Status
            });
        }


        [HttpDelete("{id}")]
        public IActionResult DeleteOrder(int id)
        {
            var order = _context.Orders.Include(o => o.OrderDetails).FirstOrDefault(o => o.OrderId == id);
            if (order == null)
            {
                return NotFound(new { message = "Không tìm thấy đơn hàng" });
            }
            _context.OrderDetails.RemoveRange(order.OrderDetails);
            _context.Orders.Remove(order);
            _context.SaveChanges();
            return Ok(" Xoá đơn hàng thành công");
        }
    }
}
