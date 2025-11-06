using AutoMapper;
using ProjectPRM392.DTO;
using ProjectPRM392.Models;

namespace ProjectPRM392.Mappers
{
    public class OrderProfile : Profile
    {
        public OrderProfile() 
        {
            CreateMap<CreateOrderDTO, Order>()
               .ForMember(dest => dest.TotalAmount, opt => opt.MapFrom(src => src.TotalPrice))
               .ForMember(dest => dest.OrderDate, opt => opt.MapFrom(src => DateTime.Now))
               .ForMember(dest => dest.OrderDetails, opt => opt.MapFrom(src => src.OrderDetails));

            CreateMap<Order, OrderDTO>()
                .ForMember(dest => dest.TotalPrice, opt => opt.MapFrom(src => src.TotalAmount))
                .ForMember(dest => dest.OrderDetails, opt => opt.MapFrom(src => src.OrderDetails));
        }
    }
}
