using AutoMapper;
using ProjectPRM392.DTO;
using ProjectPRM392.Models;

namespace ProjectPRM392.Mappers
{
    public class OrderDetailProfile : Profile
    {
        public OrderDetailProfile() 
        {
            CreateMap<CreateOrderDetailDTO, OrderDetail>();

            CreateMap<OrderDetail, OrderDetailDTO>()
                .ForMember(dest => dest.ProductName, opt => opt.MapFrom(src => src.Product.Name))
                .ForMember(dest => dest.UnitPrice, opt => opt.MapFrom(src => src.Product.Price));
        }
    }
}
