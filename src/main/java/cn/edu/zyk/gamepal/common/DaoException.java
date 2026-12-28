package cn.edu.zyk.gamepal.common;

/** DAO 层统一受检异常。 */
public class DaoException extends RuntimeException {
    public DaoException(String msg) { super(msg); }
    public DaoException(String msg, Throwable cause) { super(msg, cause); }
}
