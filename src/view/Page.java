package view;

import javax.swing.*;
import java.awt.*;

/** Cho phép cuộn khi cửa sổ quá nhỏ để hiển thị đủ các nút. */
final class Page extends JPanel implements Scrollable {
    private final int nguongChiaCot, chieuCaoChuan, chieuCaoKhiHep;

    static JScrollPane taoVungCuon(JPanel khung, int nguongChiaCot, int chieuCaoChuan, int chieuCaoKhiHep) {
        Page trang = new Page(khung, nguongChiaCot, chieuCaoChuan, chieuCaoKhiHep);
        JScrollPane khungCuon = new JScrollPane(trang);
        khungCuon.setBorder(null);
        khungCuon.getVerticalScrollBar().setUnitIncrement(32);
        khungCuon.getHorizontalScrollBar().setUnitIncrement(32);
        return khungCuon;
    }

    private Page(JPanel khung, int nguongChiaCot, int chieuCaoChuan, int chieuCaoKhiHep) {
        super(new BorderLayout());
        this.nguongChiaCot = nguongChiaCot;
        this.chieuCaoChuan = chieuCaoChuan;
        this.chieuCaoKhiHep = chieuCaoKhiHep;
        add(khung);
    }

    public Dimension getPreferredSize() {
        int chieuRong = getParent() instanceof JViewport vungNhin ? vungNhin.getWidth() : 980;
        return new Dimension(
                Math.max(460, chieuRong), chieuRong < nguongChiaCot ? chieuCaoKhiHep : chieuCaoChuan);
    }

    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    public boolean getScrollableTracksViewportWidth() {
        return getParent().getWidth() >= 460;
    }

    public boolean getScrollableTracksViewportHeight() {
        return getParent().getHeight() >= getPreferredSize().height;
    }

    public int getScrollableUnitIncrement(Rectangle vungNhin, int phuong, int huong) {
        return 32;
    }

    public int getScrollableBlockIncrement(Rectangle vungNhin, int phuong, int huong) {
        return Math.max(32, (phuong == SwingConstants.VERTICAL ? vungNhin.height : vungNhin.width) - 45);
    }

    // Giảm số cột khi cửa sổ thu hẹp.
    static JPanel taoLuoi(int nguong, int soCotMacDinh, int soCotKhiHep, int khoangCach) {
        JPanel khung = new JPanel(new GridLayout(0, soCotMacDinh, khoangCach, khoangCach)) {
            @Override
            public void doLayout() {
                int soCot = getWidth() < nguong ? soCotKhiHep : soCotMacDinh;
                int soLuong = 0;
                for (Component thanhPhan : getComponents())
                    if (thanhPhan.isVisible())
                        soLuong++;
                if (soLuong == 0)
                    return;
                soCot = Math.min(soCot, soLuong);
                int soHang = (soLuong + soCot - 1) / soCot;
                int chieuRong = (getWidth() - (soCot - 1) * khoangCach) / soCot;
                int chieuCao = (getHeight() - (soHang - 1) * khoangCach) / soHang;
                int chiSo = 0;
                for (Component thanhPhan : getComponents())
                    if (thanhPhan.isVisible()) {
                        thanhPhan.setBounds(chiSo % soCot * (chieuRong + khoangCach),
                                chiSo / soCot * (chieuCao + khoangCach), chieuRong, chieuCao);
                        chiSo++;
                    }
            }
        };
        khung.setOpaque(false);
        return khung;
    }

    static JPanel taoThanhCongCu(JComponent tieuDe, JComponent cacThaoTac, int nguong) {
        JPanel khung = new JPanel(new BorderLayout(8, 6)) {
            @Override
            public Dimension getPreferredSize() {
                int chieuRong = getParent() == null ? 1000 : getParent().getWidth();
                int caoTieuDe = tieuDe.getPreferredSize().height,
                    caoThaoTac = cacThaoTac.getPreferredSize().height;
                return new Dimension(
                        0, chieuRong < nguong ? caoTieuDe + caoThaoTac + 6 : Math.max(caoTieuDe, caoThaoTac));
            }
            @Override
            public void doLayout() {
                int toaDoY = getParent().getWidth() < nguong ? tieuDe.getPreferredSize().height + 6 : 0;
                int chieuRong =
                        toaDoY > 0 ? getWidth() : Math.min(cacThaoTac.getPreferredSize().width, getWidth());
                tieuDe.setBounds(0, 0, toaDoY > 0 ? getWidth() : getWidth() - chieuRong,
                        toaDoY > 0 ? toaDoY - 6 : getHeight());
                cacThaoTac.setBounds(getWidth() - chieuRong, toaDoY, chieuRong, getHeight() - toaDoY);
            }
        };
        khung.setOpaque(false);
        khung.add(tieuDe, BorderLayout.WEST);
        khung.add(cacThaoTac, BorderLayout.EAST);
        return khung;
    }
}
