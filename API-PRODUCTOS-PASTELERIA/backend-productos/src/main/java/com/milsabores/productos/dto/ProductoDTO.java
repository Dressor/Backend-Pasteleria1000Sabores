package com.milsabores.productos.dto;

import java.math.BigDecimal;

public class ProductoDTO {
    public String codigo;
    public String nombre;
    public String descripcion;
    public BigDecimal precio;
    public Integer stock;
    public String categoria;

    // Aquí llega la foto codificada desde React
    public String imagenBase64;
}