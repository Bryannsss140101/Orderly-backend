package com.ordearly.ordearly.config;

import com.ordearly.ordearly.catalogo.domain.AreaProducto;
import com.ordearly.ordearly.catalogo.domain.Producto;
import com.ordearly.ordearly.catalogo.domain.ProductoRepository;
import com.ordearly.ordearly.mesa.domain.Mesa;
import com.ordearly.ordearly.mesa.domain.MesaRepository;
import com.ordearly.ordearly.usuario.domain.Rol;
import com.ordearly.ordearly.usuario.domain.Usuario;
import com.ordearly.ordearly.usuario.domain.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {
        @Bean
        CommandLineRunner initializeData(UsuarioRepository usuarios, MesaRepository mesas,
                        ProductoRepository productos, PasswordEncoder encoder) {
                return args -> {
                        if (usuarios.count() != 0)
                                return;
                        usuarios.saveAll(List.of(
                                        new Usuario("Administrador", "admin", encoder.encode("123456"), Rol.ADMIN),
                                        new Usuario("Mozo 1", "mozo1", encoder.encode("123456"), Rol.MOZO),
                                        new Usuario("Chef 1", "chef1", encoder.encode("123456"), Rol.CHEF)));
                        for (int n = 1; n <= 8; n++)
                                mesas.save(new Mesa(n, 4, "SALON"));
                        productos.saveAll(List.of(
                                        new Producto("Sopa Ramen", "Sopas", AreaProducto.COCINA,
                                                        new BigDecimal("14.00"),
                                                        new BigDecimal("1.00"), null),
                                        new Producto("Corn Dog Mixto Clásico", "Banderillas", AreaProducto.COCINA,
                                                        new BigDecimal("8.00"),
                                                        new BigDecimal("1.00"), null),
                                        new Producto("Buldak Clásico", "Tallarines", AreaProducto.COCINA,
                                                        new BigDecimal("15.00"),
                                                        new BigDecimal("1.00"), null),
                                        new Producto("Alitas Coreanas", "Frituras", AreaProducto.COCINA,
                                                        new BigDecimal("17.00"),
                                                        new BigDecimal("1.00"), null),
                                        new Producto("Bubble Tea Fresa", "Bebidas", AreaProducto.COCINA,
                                                        new BigDecimal("10.00"),
                                                        new BigDecimal("0.00"), null),
                                        new Producto("Poping Boba Maracuya", "Bebidas", AreaProducto.COCINA,
                                                        new BigDecimal("11.00"),
                                                        new BigDecimal("0.00"), null),
                                        new Producto("Mochi", "Postres", AreaProducto.ESTANTE,
                                                        new BigDecimal("6.00"),
                                                        new BigDecimal("0.00"), 15),
                                        new Producto("TAMS", "Bebidas", AreaProducto.ESTANTE,
                                                        new BigDecimal("5.00"),
                                                        new BigDecimal("0.00"), 15),
                                        new Producto("Souju", "Bebidas Alcoholicas", AreaProducto.ESTANTE,
                                                        new BigDecimal("16.00"),
                                                        new BigDecimal("0.00"), 20),
                                        new Producto("Pepero", "Snacks", AreaProducto.ESTANTE,
                                                        new BigDecimal("7.00"),
                                                        new BigDecimal("0.00"), 20),
                                        new Producto("Huevo Extra", "Adicionales", AreaProducto.ADICIONAL,
                                                        new BigDecimal("1.00"),
                                                        new BigDecimal("0.00"), null),
                                        new Producto("Tocino Extra", "Adicionales", AreaProducto.ADICIONAL,
                                                        new BigDecimal("3.00"),
                                                        new BigDecimal("0.00"), null)));
                };
        }
}
