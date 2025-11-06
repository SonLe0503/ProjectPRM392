using AutoMapper;
using ProjectPRM392.DTO;
using ProjectPRM392.Models;

namespace ProjectPRM392.Mappers
{
    public class ProductImageProfile : Profile
    {
        public ProductImageProfile()
        {
            CreateMap<ProductImage, ProductImageDTO>();
            CreateMap<CreateProductImageDTO, ProductImage>();
            CreateMap<UpdateProductImageDTO, ProductImage>();
        }
    }
}
