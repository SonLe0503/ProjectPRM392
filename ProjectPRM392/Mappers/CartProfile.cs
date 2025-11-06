using AutoMapper;
using ProjectPRM392.DTO;
using ProjectPRM392.Models;

namespace ProjectPRM392.Mappers
{
    public class CartProfile : Profile
    {
        public CartProfile() 
        {
            CreateMap<Cart, CartDTO>()
               .ForMember(dest => dest.ProductName, opt => opt.MapFrom(src => src.Product.Name))
               .ForMember(dest => dest.CategoryName, opt => opt.MapFrom(src => src.Product.Category.Name))
               .ForMember(dest => dest.UnitPrice, opt => opt.MapFrom(src => src.Product.Price))
               .ForMember(dest => dest.ImgUrl, opt => opt.MapFrom(src => src.Product.ImageUrl))
               .ForMember(dest => dest.TotalPrice, opt => opt.MapFrom(src => src.Product.Price * src.Quantity));
        }
    }
}
