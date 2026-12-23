import 'ho_tro.dart';

/// Một ảnh của phòng (backend trả trong `anh_phong` của GET /phong/:id).
class AnhPhong {
  const AnhPhong({
    required this.id,
    required this.url,
    this.laDaiDien = false,
    this.thuTu = 0,
  });

  final int id;
  final String url;
  final bool laDaiDien;
  final int thuTu;

  factory AnhPhong.tuJson(Map<String, dynamic> json) {
    return AnhPhong(
      id: soNguyen(json['id']),
      url: chuoi(json['url']).trim(),
      laDaiDien: json['la_dai_dien'] == true,
      thuTu: soNguyen(json['thu_tu']),
    );
  }
}

/// Một phòng trọ trả về từ GET /phong (công khai, không cần đăng nhập).
class Phong {
  const Phong({
    required this.id,
    required this.khuTroId,
    required this.soPhong,
    required this.dienTich,
    required this.giaThue,
    required this.sucChua,
    required this.trangThai,
    this.anhUrl,
    this.anhPhong = const [],
    this.tenKhu = '',
    this.diaChi = '',
    this.phuongXa = '',
    this.tienIch = '',
    this.giaDien = 0,
    this.giaNuoc = 0,
    this.phiRac = 0,
    this.phiGuiXe = 0,
    this.tongSo = 0,
    this.tenChuTro = '',
    this.sdtChuTro = '',
  });

  final int id;
  final int khuTroId;
  final String soPhong;
  final double dienTich;
  final int giaThue;
  final int sucChua;
  final String trangThai;

  /// Ảnh đại diện dạng chuỗi (giữ tương thích; list phòng dùng trường này).
  final String? anhUrl;

  /// Danh sách ảnh chi tiết, chỉ có ở GET /phong/:id.
  final List<AnhPhong> anhPhong;
  final String tenKhu;
  final String diaChi;
  final String phuongXa;
  final String tienIch;
  final int giaDien;
  final int giaNuoc;
  final int phiRac;
  final int phiGuiXe;

  /// Chỉ có ở GET /phong/:id (dùng cho màn chi tiết).
  final String tenChuTro;
  final String sdtChuTro;

  /// Tổng số phòng khớp bộ lọc (backend trả kèm trong mỗi dòng).
  final int tongSo;

  bool get conTrong => trangThai == 'TRONG';

  String get nhanTrangThai {
    switch (trangThai) {
      case 'TRONG':
        return 'Còn trống';
      case 'DA_THUE':
        return 'Đã thuê';
      case 'DANG_SUA':
        return 'Đang sửa chữa';
      default:
        return trangThai;
    }
  }

  /// Danh sách ảnh để vuốt trong màn chi tiết: ảnh đại diện xếp trước, rồi
  /// theo `thu_tu`, cuối cùng theo `id`. Nếu backend chưa có `anh_phong` thì
  /// lùi về `anh_url` để không mất ảnh cũ.
  List<AnhPhong> get dsAnhHienThi {
    final hopLe = anhPhong.where((a) => a.url.trim().isNotEmpty).toList()
      ..sort((a, b) {
        if (a.laDaiDien != b.laDaiDien) {
          return a.laDaiDien ? -1 : 1;
        }
        final theoThuTu = a.thuTu.compareTo(b.thuTu);
        if (theoThuTu != 0) {
          return theoThuTu;
        }
        return a.id.compareTo(b.id);
      });
    if (hopLe.isNotEmpty) {
      return hopLe;
    }
    final url = (anhUrl ?? '').trim();
    if (url.isNotEmpty) {
      return [AnhPhong(id: 0, url: url, laDaiDien: true, thuTu: 1)];
    }
    return const [];
  }

  /// URL ảnh đại diện dùng cho thẻ phòng ở danh sách.
  String? get anhDaiDienUrl {
    final ds = dsAnhHienThi;
    return ds.isEmpty ? null : ds.first.url;
  }

  factory Phong.tuJson(Map<String, dynamic> json) {
    final dsAnhJson = json['anh_phong'];
    final dsAnh = dsAnhJson is List
        ? dsAnhJson
            .whereType<Map>()
            .map((e) => AnhPhong.tuJson(Map<String, dynamic>.from(e)))
            .toList()
        : const <AnhPhong>[];
    return Phong(
      id: soNguyen(json['id']),
      khuTroId: soNguyen(json['khu_tro_id']),
      soPhong: chuoi(json['so_phong']),
      dienTich: soThuc(json['dien_tich']),
      giaThue: soNguyen(json['gia_thue']),
      sucChua: soNguyen(json['suc_chua']),
      trangThai: chuoi(json['trang_thai']),
      anhUrl: json['anh_url']?.toString(),
      anhPhong: List<AnhPhong>.unmodifiable(dsAnh),
      tenKhu: chuoi(json['ten_khu']),
      diaChi: chuoi(json['dia_chi']),
      phuongXa: chuoi(json['phuong_xa']),
      tienIch: chuoi(json['tien_ich']),
      giaDien: soNguyen(json['gia_dien']),
      giaNuoc: soNguyen(json['gia_nuoc']),
      phiRac: soNguyen(json['phi_rac']),
      phiGuiXe: soNguyen(json['phi_gui_xe']),
      tongSo: soNguyen(json['tong_so']),
      tenChuTro: chuoi(json['ten_chu_tro']),
      sdtChuTro: chuoi(json['sdt_chu_tro']),
    );
  }

  /// Danh sách tiện ích tách từ chuỗi "Wifi, camera 24/7, ...".
  List<String> get dsTienIch => tienIch
      .split(',')
      .map((e) => e.trim())
      .where((e) => e.isNotEmpty)
      .toList();
}
