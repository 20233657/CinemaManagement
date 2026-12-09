package com.cinema.servlet.admin;

import com.cinema.dao.ProductDAO;
import com.cinema.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;

/** Quản lý bắp nước, combo và quà lưu niệm: sửa giá, tồn kho, bật/tắt bán, thêm mới. */
@WebServlet(name = "AdminProductServlet", urlPatterns = {"/admin/products"})
public class AdminProductServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("products", productDAO.getAll());
        req.getRequestDispatcher("/views/admin/product_list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        try {
            Product p = new Product();
            p.setName(req.getParameter("name").trim());
            p.setDescription(req.getParameter("description"));
            p.setPrice(new BigDecimal(req.getParameter("price").trim()));
            p.setCategory(req.getParameter("category"));
            String stock = req.getParameter("stock");
            p.setStock(stock == null || stock.trim().isEmpty() ? null : Integer.valueOf(stock.trim()));
            p.setActive(req.getParameter("active") != null);

            if (p.getName().isEmpty() || p.getPrice().signum() < 0 || (p.getStock() != null && p.getStock() < 0)) {
                throw new IllegalArgumentException();
            }
            String id = req.getParameter("productId");
            boolean ok;
            if (id == null || id.isEmpty()) {
                p.setImageUrl(null);   // dùng ảnh mặc định theo loại, có thể sửa trong CSDL
                ok = productDAO.insert(p);
            } else {
                p.setProductId(Integer.parseInt(id));
                ok = productDAO.update(p);
            }
            session.setAttribute("adminMsg", ok ? "Đã lưu sản phẩm." : "Không lưu được sản phẩm.");
        } catch (Exception e) {
            session.setAttribute("adminMsg", "Dữ liệu không hợp lệ (tên, giá hoặc tồn kho).");
        }
        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }
}
