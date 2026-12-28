package cn.edu.zyk.gamepal.service;

import cn.edu.zyk.gamepal.common.DBUtil;
import cn.edu.zyk.gamepal.common.PageResult;
import cn.edu.zyk.gamepal.dao.CompanionDao;
import cn.edu.zyk.gamepal.dao.ServiceDao;
import cn.edu.zyk.gamepal.entity.Companion;
import cn.edu.zyk.gamepal.entity.GameService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CompanionService {

    private final CompanionDao companionDao = new CompanionDao();
    private final ServiceDao serviceDao = new ServiceDao();

    public PageResult<Companion> search(String game, String keyword, String sort,
                                        int page, int size) {
        if (page < 1) page = 1;
        if (size < 1 || size > 30) size = 6;
        try (Connection conn = DBUtil.getConnection()) {
            List<Companion> rows = companionDao.search(conn, game, keyword, sort, page, size);
            int total = companionDao.count(conn, game, keyword);
            return new PageResult<>(rows, total, page, size);
        } catch (SQLException e) {
            throw new RuntimeException("查询陪玩师失败", e);
        }
    }

    public Companion findById(long id) {
        try (Connection conn = DBUtil.getConnection()) {
            return companionDao.findById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException("查询陪玩师失败", e);
        }
    }

    public List<GameService> listServicesByGame(String game) {
        try (Connection conn = DBUtil.getConnection()) {
            return serviceDao.listByGame(conn, game);
        } catch (SQLException e) {
            throw new RuntimeException("查询服务失败", e);
        }
    }
}
