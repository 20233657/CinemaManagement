package com.cinema.bll;

import com.cinema.dal.GheDAO;
import com.cinema.model.Ghe;

import java.util.List;

public class GheService {

    private final GheDAO gheDAO = new GheDAO();

    public List<Ghe> getGheTheoPhongVaLichChieu(int phongId, int lichChieuId) {
        return gheDAO.getGheTheoPhongVaLichChieu(phongId, lichChieuId);
    }

    public Ghe getGheTheoId(int id) {
        return gheDAO.getById(id);
    }
}
