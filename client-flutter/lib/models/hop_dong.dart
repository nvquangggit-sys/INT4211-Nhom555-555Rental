import 'ho_tro.dart';

/// Hợp đồng thuê của chính người đang đăng nhập (GET /hop-dong/cua-toi).
///
/// Các cột DATE (`bat_dau`, `ket_thuc`, `ngay_mong_ket_thuc`, `ngay_bao_cham_dut`)
/// backend trả chuỗi `YYYY-MM-DD`; riêng `ban_giao_luc` là TIMESTAMPTZ dạng ISO.
class HopDong {
  const HopDong({
    required this.id,
    required this.phongId,
    required this.nguoiThueId,
    this.batDau,
    this.ketThuc,
    this.tienCoc = 0,
    this.soNguoi = 1,
    this.trangThai = '',
    this.soPhong = '',
    this.dienTich = 0,
    this.giaThue = 0,
    this.anhUrl,
    this.tenKhu = '',
    this.diaChi = '',
    this.phuongXa = '',
    this.tenChuTro = '',
    this.sdtChuTro = '',
    this.soNgayConLai = 0,
    this.ngayMongKetThuc,
    this.soNgayToiMongKetThuc,
    this.lyDoChamDut,
    this.daBanGiao = false,
    this.banGiaoLuc,
    this.ngayBaoChamDut,
  });

  final int id;
  final int phongId;
  final int nguoiThueId;
  final DateTime? batDau;
  final DateTime? ketThuc;
  final int tienCoc;
  final int soNguoi;
  final String trangThai;
  final String soPhong;
  final double dienTich;
  final int giaThue;
  final String? anhUrl;
  final String tenKhu;
  final String diaChi;
  final String phuongXa;
  final String tenChuTro;
  final String sdtChuTro;

  /// Số ngày còn lại tới ngày hết hạn (âm = đã hết hạn).
  final int soNgayConLai;

  /// Ngày chủ trọ dự kiến kết thúc hợp đồng (khi đã báo chấm dứt).
  final DateTime? ngayMongKetThuc;

  /// Số ngày còn lại tới `ngay_mong_ket_thuc` (null nếu chưa báo chấm dứt).
  final int? soNgayToiMongKetThuc;
  final String? lyDoChamDut;
  final bool daBanGiao;
  final DateTime? banGiaoLuc;
  final DateTime? ngayBaoChamDut;

  bool get choChamDut => trangThai == 'CHO_CHAM_DUT';
  bool get daChamDut => trangThai == 'DA_CHAM_DUT';

  /// Sắp hết hạn khi còn 0..30 ngày và hợp đồng chưa bị báo/đã chấm dứt
  /// (cùng điều kiện với `contracts_screen.dart`).
  bool get sapHetHan =>
      !daBaoChamDut && soNgayConLai >= 0 && soNgayConLai <= 30;

  /// Hợp đồng còn hiệu lực theo backend: `HIEU_LUC` hoặc `CHO_CHAM_DUT`
  /// (chỉ các trạng thái này mới được khai báo lưu trú / báo sự cố).
  bool get conHieuLuc => trangThai == 'HIEU_LUC' || trangThai == 'CHO_CHAM_DUT';

  /// Đã có thông tin chấm dứt (chủ trọ báo hoặc đã kết thúc) thì không hiện
  /// cảnh báo "sắp/đã hết hạn hợp đồng" theo ngày kết thúc cũ nữa.
  bool get daBaoChamDut =>
      choChamDut || daChamDut || ngayBaoChamDut != null || ngayMongKetThuc != null;

  String get nhanTrangThai {
    switch (trangThai) {
      case 'HIEU_LUC':
        return 'Đang hiệu lực';
      case 'CHO_CHAM_DUT':
        return 'Sắp kết thúc';
      case 'DA_CHAM_DUT':
        return 'Đã kết thúc';
      case 'HET_HAN':
        return 'Hết hạn';
      case 'DA_HUY':
        return 'Đã hủy';
      default:
        return trangThai;
    }
  }

  factory HopDong.tuJson(Map<String, dynamic> json) {
    return HopDong(
      id: soNguyen(json['id']),
      phongId: soNguyen(json['phong_id']),
      nguoiThueId: soNguyen(json['nguoi_thue_id']),
      batDau: _docNgay(json['bat_dau']),
      ketThuc: _docNgay(json['ket_thuc']),
      tienCoc: soNguyen(json['tien_coc']),
      soNguoi: soNguyen(json['so_nguoi']),
      trangThai: chuoi(json['trang_thai']),
      soPhong: chuoi(json['so_phong']),
      dienTich: soThuc(json['dien_tich']),
      giaThue: soNguyen(json['gia_thue']),
      anhUrl: json['anh_url']?.toString(),
      tenKhu: chuoi(json['ten_khu']),
      diaChi: chuoi(json['dia_chi']),
      phuongXa: chuoi(json['phuong_xa']),
      tenChuTro: chuoi(json['ten_chu_tro']),
      sdtChuTro: chuoi(json['sdt_chu_tro']),
      soNgayConLai: soNguyen(json['so_ngay_con_lai']),
      ngayMongKetThuc: _docNgay(json['ngay_mong_ket_thuc']),
      soNgayToiMongKetThuc: json['so_ngay_toi_mong_ket_thuc'] == null
          ? null
          : soNguyen(json['so_ngay_toi_mong_ket_thuc']),
      lyDoChamDut: json['ly_do_cham_dut']?.toString(),
      daBanGiao: json['da_ban_giao'] == true,
      banGiaoLuc: _docNgay(json['ban_giao_luc']),
      ngayBaoChamDut: _docNgay(json['ngay_bao_cham_dut']),
    );
  }
}

DateTime? _docNgay(dynamic giaTri) {
  if (giaTri == null) {
    return null;
  }
  if (giaTri is DateTime) {
    return giaTri;
  }
  return DateTime.tryParse(giaTri.toString());
}
