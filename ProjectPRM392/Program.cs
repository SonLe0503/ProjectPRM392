using Microsoft.EntityFrameworkCore;
using ProjectPRM392.Mappers;
using ProjectPRM392.Models;

var builder = WebApplication.CreateBuilder(args);

builder.Services.AddDbContext<ProjectPrm392Context>(
    opt => opt.UseSqlServer(builder.Configuration.GetConnectionString("MyCnn")));
builder.Services.AddControllers();
builder.Services.AddSwaggerGen();
builder.Services.AddAutoMapper(typeof(RegisterProfile).Assembly);
var app = builder.Build();
app.UseSwagger();
app.UseSwaggerUI();
app.MapControllers();

app.Run();
