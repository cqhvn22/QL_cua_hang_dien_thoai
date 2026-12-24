package repository;

import java.io.Serializable;
import java.util.*;
import java.util.function.Function;
import util.FileIOUtil;

public abstract class FileRepository<T extends Serializable> implements IRepository<T, String> {
    private final String tenTep;
    private final Function<T, String> hamLayMa;
    private Map<String, T> duLieuTheoMa = new LinkedHashMap<>();

    protected FileRepository(String tenTep, Class<T> kieu, Function<T, String> hamLayMa) {
        this.tenTep = tenTep;
        this.hamLayMa = hamLayMa;
        for (T dong : FileIOUtil.docDanhSach(tenTep, kieu)) {
            String maDaChuanHoa = chuanHoaMa(hamLayMa.apply(dong));
            if (maDaChuanHoa.isEmpty() || duLieuTheoMa.put(maDaChuanHoa, dong) != null)
                throw new IllegalStateException("Mã trống hoặc trùng trong " + tenTep);
        }
    }

    private String chuanHoaMa(String giaTri) {
        return giaTri == null ? "" : giaTri.trim().toUpperCase(Locale.ROOT);
    }

    public List<T> layTatCa() {
        return new ArrayList<>(duLieuTheoMa.values());
    }

    public Optional<T> timTheoMa(String giaTri) {
        return Optional.ofNullable(duLieuTheoMa.get(chuanHoaMa(giaTri)));
    }

    public boolean tonTaiMa(String giaTri) {
        return duLieuTheoMa.containsKey(chuanHoaMa(giaTri));
    }

    private FileIOUtil.Change taoThayDoi(Map<String, T> duLieuMoi) {
        return new FileIOUtil.Change(
                tenTep, new ArrayList<>(duLieuMoi.values()), () -> duLieuTheoMa = duLieuMoi);
    }

    public FileIOUtil.Change chuanBiLuu(Collection<T> cacBanGhiMoi) {
        Map<String, T> duLieuMoi = new LinkedHashMap<>(duLieuTheoMa);
        for (T dong : cacBanGhiMoi)
            duLieuMoi.put(chuanHoaMa(hamLayMa.apply(dong)), dong);
        return taoThayDoi(duLieuMoi);
    }

    public void luu(T dong) {
        FileIOUtil.luuDongBo(chuanBiLuu(List.of(dong)));
    }

    public void capNhat(T dong) {
        luu(dong);
    }

    public void xoaTheoMa(String giaTri) {
        Map<String, T> duLieuMoi = new LinkedHashMap<>(duLieuTheoMa);
        if (duLieuMoi.remove(chuanHoaMa(giaTri)) != null)
            FileIOUtil.luuDongBo(taoThayDoi(duLieuMoi));
    }
}
