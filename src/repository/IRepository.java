package repository;

import java.util.List;
import java.util.Optional;

public interface IRepository<T, ID> {
    List<T> layTatCa();
    Optional<T> timTheoMa(ID ma);
    boolean tonTaiMa(ID ma);
    void luu(T banGhi);
    void capNhat(T banGhi);
    void xoaTheoMa(ID ma);
}
