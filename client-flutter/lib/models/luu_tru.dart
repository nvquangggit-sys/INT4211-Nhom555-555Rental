import 'ho_tro.dart';

/// CCCD hợp lệ theo backend: đúng 9 hoặc 12 chữ số.
bool laCccdHopLe(String? cccd) {
  final s = (cccd ?? '').trim();
  return RegExp(r'^(?:[0-9]{9}|[0-9]{12})$').hasMatch(s);
}

/// Ngày sinh hợp lệ dạng YYYY-MM-DD (rỗng/null được phép).
bool laNgaySinhHopLe(String? ngaySinh) {
  final s = (ngaySinh ?? '').trim();
  if (s.isEmpty) {
    return true;
  }
  if (!RegExp(r'^\d{4}-\d{2}-\d{2}$').hasMatch(s)) {
    return false;
  }
  final d = DateTime.tryParse('${s}T00:00:00Z');
  if (d == null) {
    return false;
  }
  final thang = d.month.toString().padLeft(2, '0');
  final ngay = d.day.toString().padLeft(2, '0');
  return '${d.year.toString().padLeft(4, '0')}-$thang-$ngay' == s;
}

/// Ngày sinh từ API về chuỗi `YYYY-MM-DD` để điền lại form sửa.
/// Backend cũ có thể trả ISO timestamp (cột DATE bị tuần tự hoá theo giờ máy chủ,
/// vd "1998-03-11T17:00:00.000Z" ứng với ngày 12/03/1998 giờ Việt Nam); khi đó
/// quy đổi theo UTC+7 rồi lấy phần ngày.
String? chuanHoaNgaySinhJson(dynamic giaTri) {
  if (giaTri == null) {
    return null;
  }
  final s = giaTri.toString().trim();
  if (s.isEmpty) {
    return null;
  }
  if (RegExp(r'^\d{4}-\d{2}-\d{2}$').hasMatch(s)) {
    return s;
  }
  final d = DateTime.tryParse(s);
  if (d == null) {
    return s;
  }
  final vn = d.toUtc().add(const Duration(hours: 7));
  final thang = vn.month.toString().padLeft(2, '0');
  final ngay = vn.day.toString().padLeft(2, '0');
  return '${vn.year.toString().padLeft(4, '0')}-$thang-$ngay';
}

DateTime? _docNgay(dynamic giaTri) {
  if (giaTri == null) {
    return null;
  }
  if (giaTri is DateTime) {
    return giaTri;
  }
  final s = giaTri.toString().trim();
  if (s.isEmpty) {
    return null;
  }
  return DateTime.tryParse(s);
}

/// Một dòng `nguoi_luu_tru` của người thuê (GET /luu-tru/cua-toi).
class NguoiLuuTru {
  const NguoiLuuTru({
    required this.id,
    required this.nguoiThueId,
    required this.phongId,
    required this.nhomKhai,
    required this.hinhThuc,
    required this.vaiTro,
    required this.hoTen,
    required this.cccd,
    this.ngaySinh,
    this.sdt,
    this.quanHe,
    required this.trangThai,
    this.lyDoTuChoi,
    this.nguoiDuyetId,
    this.duyetLuc,
    this.taoLuc,
    this.capNhatLuc,
    this.soPhong = '',
    this.khuTroId = 0,
    this.tenKhu = '',
    this.khuVuc = '',
    this.tenNguoiDuyet,
  });

  final int id;
  final int nguoiThueId;
  final int phongId;
  final String nhomKhai;
  final String hinhThuc;
  final String vaiTro;
  final String hoTen;
  final String cccd;
  final String? ngaySinh;
  final String? sdt;
  final String? quanHe;
  final String trangThai;
  final String? lyDoTuChoi;
  final int? nguoiDuyetId;
  final DateTime? duyetLuc;
  final DateTime? taoLuc;
  final DateTime? capNhatLuc;

  /// Chỉ có ở GET /luu-tru/cua-toi (join phòng + khu + người duyệt).
  final String soPhong;
  final int khuTroId;
  final String tenKhu;
  final String khuVuc;
  final String? tenNguoiDuyet;

  bool get laDaiDien => vaiTro == 'DAI_DIEN' || vaiTro == 'BAN_THAN';
  bool get choDuyet => trangThai == 'CHO_DUYET';
  bool get daDuyet => trangThai == 'DA_DUYET';
  bool get biTuChoi => trangThai == 'TU_CHOI';
  bool get daRoi => trangThai == 'DA_ROI';

  String get nhanVaiTro {
    switch (vaiTro) {
      case 'DAI_DIEN':
        return 'Đại diện';
      case 'THANH_VIEN':
        return 'Thành viên';
      case 'BAN_THAN':
        return 'Bản thân';
      default:
        return vaiTro;
    }
  }

  String get nhanTrangThai {
    switch (trangThai) {
      case 'CHO_DUYET':
        return 'Chờ duyệt';
      case 'DA_DUYET':
        return 'Đã duyệt';
      case 'TU_CHOI':
        return 'Bị từ chối';
      case 'DA_ROI':
        return 'Đã ngừng lưu trú';
      default:
        return trangThai;
    }
  }

  String get nhanHinhThuc => tenHinhThuc(hinhThuc);

  factory NguoiLuuTru.tuJson(Map<String, dynamic> json) {
    return NguoiLuuTru(
      id: soNguyen(json['id']),
      nguoiThueId: soNguyen(json['nguoi_thue_id']),
      phongId: soNguyen(json['phong_id']),
      nhomKhai: chuoi(json['nhom_khai']),
      hinhThuc: chuoi(json['hinh_thuc']),
      vaiTro: chuoi(json['vai_tro']),
      hoTen: chuoi(json['ho_ten']),
      cccd: chuoi(json['cccd']),
      ngaySinh: chuanHoaNgaySinhJson(json['ngay_sinh']),
      sdt: json['sdt']?.toString(),
      quanHe: json['quan_he']?.toString(),
      trangThai: chuoi(json['trang_thai']),
      lyDoTuChoi: json['ly_do_tu_choi']?.toString(),
      nguoiDuyetId:
          json['nguoi_duyet_id'] == null ? null : soNguyen(json['nguoi_duyet_id']),
      duyetLuc: _docNgay(json['duyet_luc']),
      taoLuc: _docNgay(json['tao_luc']),
      capNhatLuc: _docNgay(json['cap_nhat_luc']),
      soPhong: chuoi(json['so_phong']),
      khuTroId: soNguyen(json['khu_tro_id']),
      tenKhu: chuoi(json['ten_khu']),
      khuVuc: chuoi(json['khu_vuc']),
      tenNguoiDuyet: json['ten_nguoi_duyet']?.toString(),
    );
  }
}

String tenHinhThuc(String ma) {
  switch (ma) {
    case 'GIA_DINH':
      return 'Gia đình';
    case 'O_GHEP':
      return 'Ở ghép';
    default:
      return ma;
  }
}

/// Một nhóm khai báo lưu trú (cùng `nhom_khai` + phòng).
///
/// - GIA_DINH: `daiDien` (DAI_DIEN) + các thành viên (THANH_VIEN).
/// - O_GHEP: một dòng duy nhất (BAN_THAN).
class LuuTru {
  const LuuTru({
    required this.nhomKhai,
    required this.hinhThuc,
    required this.phongId,
    required this.soPhong,
    required this.tenKhu,
    required this.banGhi,
  });

  final String nhomKhai;
  final String hinhThuc;
  final int phongId;
  final String soPhong;
  final String tenKhu;
  final List<NguoiLuuTru> banGhi;

  /// Người đại diện (hoặc bản thân nếu ở ghép) — dòng đầu nhóm.
  NguoiLuuTru get daiDien {
    for (final x in banGhi) {
      if (x.vaiTro == 'DAI_DIEN' || x.vaiTro == 'BAN_THAN') {
        return x;
      }
    }
    return banGhi.first;
  }

  List<NguoiLuuTru> get thanhVien =>
      banGhi.where((x) => x.vaiTro == 'THANH_VIEN').toList();

  String get nhanHinhThuc => tenHinhThuc(hinhThuc);

  bool get coTheSua =>
      banGhi.isNotEmpty &&
      banGhi.every((x) => x.trangThai == 'CHO_DUYET' || x.trangThai == 'TU_CHOI');

  /// Mã trạng thái chung của nhóm để tô màu (ưu tiên chờ duyệt > từ chối >
  /// đã ngừng > đã duyệt).
  String get maTrangThai {
    if (banGhi.any((x) => x.trangThai == 'CHO_DUYET')) {
      return 'CHO_DUYET';
    }
    if (banGhi.any((x) => x.trangThai == 'TU_CHOI')) {
      return 'TU_CHOI';
    }
    if (banGhi.isNotEmpty && banGhi.every((x) => x.trangThai == 'DA_ROI')) {
      return 'DA_ROI';
    }
    if (banGhi.any((x) => x.trangThai == 'DA_DUYET')) {
      return 'DA_DUYET';
    }
    return banGhi.isEmpty ? '' : banGhi.first.trangThai;
  }

  String get nhanTrangThai {
    switch (maTrangThai) {
      case 'CHO_DUYET':
        return 'Chờ duyệt';
      case 'DA_DUYET':
        return 'Đã duyệt';
      case 'TU_CHOI':
        return 'Bị từ chối';
      case 'DA_ROI':
        return 'Đã ngừng lưu trú';
      default:
        return maTrangThai;
    }
  }

  /// Lý do từ chối đầu tiên tìm thấy trong nhóm.
  String? get lyDoTuChoi {
    for (final x in banGhi) {
      final lyDo = (x.lyDoTuChoi ?? '').trim();
      if (lyDo.isNotEmpty) {
        return lyDo;
      }
    }
    return null;
  }

  String? get tenNguoiDuyet {
    for (final x in banGhi) {
      final ten = (x.tenNguoiDuyet ?? '').trim();
      if (ten.isNotEmpty) {
        return ten;
      }
    }
    return null;
  }

  /// Gom danh sách dòng phẳng từ API thành các nhóm, giữ thứ tự xuất hiện;
  /// trong mỗi nhóm đưa người đại diện lên đầu rồi sắp theo id.
  static List<LuuTru> tuDanhSach(List<NguoiLuuTru> ds) {
    final theoNhom = <String, List<NguoiLuuTru>>{};
    for (final x in ds) {
      final khoa = '${x.phongId}|${x.nhomKhai}';
      theoNhom.putIfAbsent(khoa, () => []).add(x);
    }
    final ketQua = <LuuTru>[];
    for (final dong in theoNhom.values) {
      dong.sort((a, b) {
        if (a.laDaiDien != b.laDaiDien) {
          return a.laDaiDien ? -1 : 1;
        }
        return a.id.compareTo(b.id);
      });
      final dau = dong.first;
      ketQua.add(LuuTru(
        nhomKhai: dau.nhomKhai,
        hinhThuc: dau.hinhThuc,
        phongId: dau.phongId,
        soPhong: dau.soPhong,
        tenKhu: dau.tenKhu,
        banGhi: List<NguoiLuuTru>.unmodifiable(dong),
      ));
    }
    return ketQua;
  }
}
