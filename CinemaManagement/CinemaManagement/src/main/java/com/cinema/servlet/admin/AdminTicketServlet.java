package com.cinema.servlet.admin;

import com.cinema.bll.GheService;
import com.cinema.bll.LichChieuService;
import com.cinema.bll.VeService;
import com.cinema.model.Ghe;
import com.cinema.model.LichChieu;
import com.cinema.model.Ve;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Presentation Layer cho chức năng Quản lý vé.
 * Toàn bộ nghiệp vụ (kiểm tra trùng ghế, validate) đã chuyển sang VeService (BLL).
 */
@WebServlet(name = "AdminTicketServlet", urlPatterns = {"/admin/ve"})
public class AdminTicketServlet extends HttpServlet {

    private final VeService veService = new VeService();
    private final LichChieuService lichChieuService = new LichChieuService();
    private final GheService gheService = new GheService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        switch (action) {
            case "new":
                req.setAttribute("danhSachLichChieu", lichChieuService.getAllLichChieu());
                req.getRequestDispatcher("/WEB-INF/views/admin/ve_form.jsp").forward(req, resp);
                break;
            case "edit": {
                int idEdit = Integer.parseInt(req.getParameter("id"));
                Ve ve = veService.getVeTheoId(idEdit);
                req.setAttribute("ve", ve);
                req.setAttribute("danhSachLichChieu", lichChieuService.getAllLichChieu());
                if (ve != null) {
                    LichChieu lc = lichChieuService.getLichChieuTheoId(ve.getLichChieuId());
                    if (lc != null) {
                        req.setAttribute("danhSachGhe", gheService.getGheTheoPhongVaLichChieu(lc.getPhongId(), lc.getId()));
                    }
                }
                req.getRequestDispatcher("/WEB-INF/views/admin/ve_form.jsp").forward(req, resp);
                break;
            }
            case "delete":
                int idDelete = Integer.parseInt(req.getParameter("id"));
                veService.xoaVe(idDelete);
                resp.sendRedirect(req.getContextPath() + "/admin/ve");
                break;
            case "ghetheoshow": {
                // Trả JSON danh sách ghế theo suất chiếu, dùng cho AJAX ở ve_form.jsp
                int lichChieuId = Integer.parseInt(req.getParameter("lichChieuId"));
                LichChieu lc = lichChieuService.getLichChieuTheoId(lichChieuId);
                List<Ghe> ghes = lc != null
                        ? gheService.getGheTheoPhongVaLichChieu(lc.getPhongId(), lichChieuId)
                        : java.util.Collections.emptyList();
                resp.setContentType("application/json;charset=UTF-8");
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < ghes.size(); i++) {
                    Ghe g = ghes.get(i);
                    if (i > 0) json.append(",");
                    json.append("{\"id\":").append(g.getId())
                        .append(",\"maGhe\":\"").append(g.getMaGhe()).append("\"")
                        .append(",\"loaiGhe\":\"").append(g.getLoaiGhe()).append("\"")
                        .append(",\"daDat\":").append(g.isDaDat())
                        .append("}");
                }
                json.append("]");
                resp.getWriter().write(json.toString());
                break;
            }
            default:
                String keyword = req.getParameter("keyword");
                List<Ve> danhSachVe = (keyword != null && !keyword.trim().isEmpty())
                        ? veService.timKiemVe(keyword.trim())
                        : veService.getAllVe();
                req.setAttribute("danhSachVe", danhSachVe);
                req.setAttribute("keyword", keyword);
                req.getRequestDispatcher("/WEB-INF/views/admin/ve_list.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String idParam = req.getParameter("id");
        boolean isEdit = idParam != null && !idParam.isEmpty();

        Ve ve = new Ve();
        if (isEdit) {
            ve.setId(Integer.parseInt(idParam));
        }
        ve.setLichChieuId(Integer.parseInt(req.getParameter("lichChieuId")));
        ve.setGheId(Integer.parseInt(req.getParameter("gheId")));
        ve.setTenKhach(req.getParameter("tenKhach"));
        ve.setSdtKhach(req.getParameter("sdtKhach"));
        ve.setGiaVe(new BigDecimal(req.getParameter("giaVe")));
        ve.setTrangThai(req.getParameter("trangThai"));

        try {
            veService.luuVe(ve, isEdit);
            resp.sendRedirect(req.getContextPath() + "/admin/ve");
        } catch (Exception e) {
            req.setAttribute("loi", e.getMessage());
            req.setAttribute("ve", ve);
            req.setAttribute("danhSachLichChieu", lichChieuService.getAllLichChieu());
            LichChieu lc = lichChieuService.getLichChieuTheoId(ve.getLichChieuId());
            if (lc != null) {
                req.setAttribute("danhSachGhe", gheService.getGheTheoPhongVaLichChieu(lc.getPhongId(), lc.getId()));
            }
            req.getRequestDispatcher("/WEB-INF/views/admin/ve_form.jsp").forward(req, resp);
        }
    }
}
