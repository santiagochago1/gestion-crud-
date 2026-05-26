package com.inventarioescolar.service;

import com.inventarioescolar.model.Producto;
import com.inventarioescolar.repository.ProductoRespository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ExcelService {

    @Autowired
    private ProductoRespository productoRepository;

    public ByteArrayInputStream exportarInventarioAExcel() throws IOException {
        String[] columnas = {"ID", "Nombre", "Ubicación", "Categoría", "Disponible", "Ocupado", "Averiado", "En Reparación", "Total"};

        // 1. Crear el libro de Excel (.xlsx) y la hoja
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Inventario General");

            // 2. Definir el estilo de la cabecera (Negrita y fondo gris claro)
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.BLACK.getIndex());

            CellStyle headerCellStyle = workbook.createCellStyle();
            headerCellStyle.setFont(headerFont);
            headerCellStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // 3. Crear la fila de la cabecera
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < columnas.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(columnas[col]);
                cell.setCellStyle(headerCellStyle);
            }

            // 4. Llenar la tabla con los productos de la Base de Datos
            List<Producto> productos = productoRepository.findAll();
            int rowIdx = 1;

            for (Producto producto : productos) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(producto.getId());
                row.createCell(1).setCellValue(producto.getNombre());
                row.createCell(2).setCellValue(producto.getUbicacion());

                // Evitamos NullPointerException si el producto no tiene categoría asignada
                String categoriaNombre = (producto.getCategoria() != null) ? producto.getCategoria().getNombre() : "Sin Categoría";
                row.createCell(3).setCellValue(categoriaNombre);

                row.createCell(4).setCellValue(producto.getCantDisponible());
                row.createCell(5).setCellValue(producto.getCantOcupada());
                row.createCell(6).setCellValue(producto.getCantAveriada());
                row.createCell(7).setCellValue(producto.getCantEnReparacion());
                row.createCell(8).setCellValue(producto.getCantTotal());
            }

            // 5. Autoajustar el tamaño de las columnas al contenido
            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}
