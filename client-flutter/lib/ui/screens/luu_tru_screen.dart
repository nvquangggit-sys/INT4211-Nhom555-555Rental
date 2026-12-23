import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../../core/api_exception.dart';
import '../../core/api_service.dart';
import '../../core/dinh_dang.dart';
import '../../models/hop_dong.dart';
import '../../models/luu_tru.dart';
import '../theme.dart';
import '../widgets/trang_thai.dart';

/// Màn "Khai báo lưu trú": xem các khai báo đã gửi (GET /luu-tru/cua-toi),
/// khai báo mới (POST /luu-tru) và sửa/gửi lại khi bị từ chối (PUT /luu-tru/:id).
class LuuTruScreen extends StatefulWidget {
  const LuuTruScreen({super.key});

  @override
  State<LuuTruScreen> createState() => _LuuTruScreenState();
}

class _LuuTruScreenState extends State<LuuTruScreen> {
  late Future<List<LuuTru>> _future;

  @override
  void initState() {
    super.initState();
    _future = _taiDanhSach();
  }

  Future<List<LuuTru>> _taiDanhSach() async {
    final duLieu = await ApiService.instance.get('/luu-tru/cua-toi');
    if (duLieu is! List) {
      return const [];
    }
    final ds = duLieu
        .whereType<Map>()
        .map((e) => NguoiLuuTru.tuJson(Map<String, dynamic>.from(e)))
        .toList();
    return LuuTru.tuDanhSach(ds);
  }

  void _taiLai() {
    setState(() {
      _future = _taiDanhSach();
    });
  }

  Future<void> _moForm({LuuTru? banDau}) async {
    List<HopDong> hopDongs;
    try {
      final duLieu = await ApiService.instance.get('/hop-dong/cua-toi');
      hopDongs = duLieu is List
          ? duLieu
              .whereType<Map>()
              .map((e) => HopDong.tuJson(Map<String, dynamic>.from(e)))
              .toList()
          : <HopDong>[];
    } on ApiException catch (loi) {
      if (!mounted) {
        return;
      }
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Không tải được hợp đồng: ${loi.thongDiep}')),
      );
      return;
    }
    // Chỉ dùng hợp đồng còn hiệu lực (HIEU_LUC/CHO_CHAM_DUT) để chọn phòng;
    // hợp đồng DA_CHAM_DUT/HET_HAN/DA_HUY không được khai báo lưu trú (backend trả 403).
    final dsDung = hopDongs.where((h) => h.conHieuLuc).toList();
    if (!mounted) {
      return;
    }
    final daGui = await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (_) => FormKhaiBaoLuuTru(hopDongs: dsDung, banDau: banDau),
      ),
    );
    if (daGui == true && mounted) {
      _taiLai();
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            banDau == null
                ? 'Đã gửi khai báo lưu trú.'
                : 'Đã gửi lại khai báo lưu trú.',
          ),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Khai báo lưu trú'),
        actions: [
          IconButton(
            tooltip: 'Tải lại',
            onPressed: _taiLai,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => _moForm(),
        backgroundColor: AppColors.brand,
        foregroundColor: Colors.white,
        icon: const Icon(Icons.add),
        label: const Text('Khai báo mới'),
      ),
      body: FutureBuilder<List<LuuTru>>(
        future: _future,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const KhungDangTai(thongDiep: 'Đang tải khai báo lưu trú…');
          }
          if (snapshot.hasError) {
            final loi = snapshot.error;
            return ManHinhLoi(
              thongDiep: loi is ApiException
                  ? loi.thongDiep
                  : 'Không kết nối được máy chủ.',
              onThuLai: _taiLai,
            );
          }
          final ds = snapshot.data ?? const [];
          if (ds.isEmpty) {
            return MucRong(
              icon: Icons.how_to_reg_outlined,
              tieuDe: 'Chưa có khai báo lưu trú',
              moTa: 'Khai báo người đang ở cùng phòng để chủ trọ duyệt theo '
                  'quy định tạm trú.',
              nhanNut: 'Khai báo lưu trú',
              onNhan: () => _moForm(),
            );
          }
          return RefreshIndicator(
            onRefresh: () async {
              _taiLai();
              await _future;
            },
            child: ListView.builder(
              padding: const EdgeInsets.fromLTRB(16, 12, 16, 96),
              itemCount: ds.length + 1,
              itemBuilder: (context, chiSo) {
                if (chiSo == 0) {
                  return Padding(
                    padding: const EdgeInsets.only(bottom: 8),
                    child: Text(
                      '${ds.length} nhóm khai báo',
                      style: const TextStyle(
                        fontSize: 13,
                        color: AppColors.chuMo,
                      ),
                    ),
                  );
                }
                final nhom = ds[chiSo - 1];
                return _TheLuuTru(
                  nhom: nhom,
                  onSua: () => _moForm(banDau: nhom),
                );
              },
            ),
          );
        },
      ),
    );
  }
}

class _TheLuuTru extends StatelessWidget {
  const _TheLuuTru({required this.nhom, required this.onSua});

  final LuuTru nhom;
  final VoidCallback onSua;

  @override
  Widget build(BuildContext context) {
    final daiDien = nhom.daiDien;
    final lyDo = nhom.lyDoTuChoi;
    final nguoiDuyet = nhom.tenNguoiDuyet;
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Card(
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Expanded(
                    child: Text(
                      'Phòng ${nhom.soPhong} · ${nhom.tenKhu}',
                      style: const TextStyle(
                        fontSize: 14.5,
                        fontWeight: FontWeight.w800,
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  NhanTrangThai(
                    ma: nhom.maTrangThai,
                    nhan: nhom.nhanTrangThai,
                  ),
                ],
              ),
              const SizedBox(height: 6),
              Wrap(
                spacing: 8,
                runSpacing: 6,
                crossAxisAlignment: WrapCrossAlignment.center,
                children: [
                  Container(
                    padding:
                        const EdgeInsets.symmetric(horizontal: 9, vertical: 3),
                    decoration: BoxDecoration(
                      color: AppColors.brandNhat,
                      borderRadius: BorderRadius.circular(20),
                    ),
                    child: Text(
                      nhom.nhanHinhThuc,
                      style: const TextStyle(
                        fontSize: 11.5,
                        fontWeight: FontWeight.w600,
                        color: AppColors.brandDam,
                      ),
                    ),
                  ),
                  Text(
                    '${nhom.banGhi.length} người',
                    style: const TextStyle(
                      fontSize: 12,
                      color: AppColors.chuMo,
                    ),
                  ),
                  if (daiDien.taoLuc != null)
                    Text(
                      'Gửi lúc ${DinhDang.ngayGio(daiDien.taoLuc)}',
                      style: const TextStyle(
                        fontSize: 12,
                        color: AppColors.chuMo,
                      ),
                    ),
                ],
              ),
              const SizedBox(height: 10),
              const Divider(height: 1),
              const SizedBox(height: 8),
              ...nhom.banGhi.map((nguoi) => _DongNguoi(nguoi: nguoi)),
              if (lyDo != null) ...[
                const SizedBox(height: 6),
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(10),
                  decoration: BoxDecoration(
                    color: AppColors.nguyHiemNen,
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: Text(
                    'Lý do từ chối: $lyDo',
                    style: const TextStyle(
                      fontSize: 12.5,
                      color: AppColors.nguyHiem,
                    ),
                  ),
                ),
              ],
              if (nguoiDuyet != null && nhom.maTrangThai == 'DA_DUYET') ...[
                const SizedBox(height: 6),
                Text(
                  'Người duyệt: $nguoiDuyet',
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.chuMo,
                  ),
                ),
              ],
              if (nhom.coTheSua) ...[
                const SizedBox(height: 10),
                Align(
                  alignment: Alignment.centerRight,
                  child: OutlinedButton.icon(
                    onPressed: onSua,
                    style: OutlinedButton.styleFrom(
                      minimumSize: const Size(0, 40),
                    ),
                    icon: const Icon(Icons.edit_outlined, size: 18),
                    label: const Text('Sửa & gửi lại'),
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

class _DongNguoi extends StatelessWidget {
  const _DongNguoi({required this.nguoi});

  final NguoiLuuTru nguoi;

  @override
  Widget build(BuildContext context) {
    final chiTiet = <String>[
      'CCCD ${nguoi.cccd}',
      if ((nguoi.quanHe ?? '').trim().isNotEmpty) nguoi.quanHe!.trim(),
      if ((nguoi.sdt ?? '').trim().isNotEmpty) nguoi.sdt!.trim(),
    ].join(' · ');
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 5),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Padding(
            padding: EdgeInsets.only(top: 1),
            child: Icon(Icons.person_outline,
                size: 17, color: AppColors.chuMo),
          ),
          const SizedBox(width: 8),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  '${nguoi.hoTen} (${nguoi.nhanVaiTro})',
                  style: const TextStyle(
                    fontSize: 13.5,
                    fontWeight: FontWeight.w600,
                  ),
                ),
                const SizedBox(height: 1),
                Text(
                  chiTiet,
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.chuMo,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(width: 8),
          Text(
            nguoi.nhanTrangThai,
            style: TextStyle(
              fontSize: 11.5,
              fontWeight: FontWeight.w600,
              color: mauTrangThai(nguoi.trangThai),
            ),
          ),
        ],
      ),
    );
  }
}

/// Form khai báo lưu trú dùng chung cho tạo mới và sửa/gửi lại.
///
/// Có thể truyền [gui] để kiểm thử widget mà không cần gọi mạng; mặc định
/// form gọi `POST /luu-tru` (tạo mới) hoặc `PUT /luu-tru/:id` (sửa nhóm).
class FormKhaiBaoLuuTru extends StatefulWidget {
  const FormKhaiBaoLuuTru({
    super.key,
    required this.hopDongs,
    this.banDau,
    this.gui,
  });

  /// Các hợp đồng của người thuê (dùng để chọn phòng đang thuê).
  final List<HopDong> hopDongs;

  /// Nhóm khai báo cần sửa; null nếu tạo mới.
  final LuuTru? banDau;

  /// Hàm gửi thay thế cho kiểm thử: `(method, path, body)`.
  final Future<void> Function(
    String method,
    String path,
    Map<String, dynamic> body,
  )? gui;

  @override
  State<FormKhaiBaoLuuTru> createState() => _FormKhaiBaoLuuTruState();
}

class _FormKhaiBaoLuuTruState extends State<FormKhaiBaoLuuTru> {
  final _hoTenDd = TextEditingController();
  final _cccdDd = TextEditingController();
  final _ngaySinhDd = TextEditingController();
  final _sdtDd = TextEditingController();
  final List<_DongThanhVien> _thanhVien = [];

  String _hinhThuc = 'GIA_DINH';
  int? _phongId;
  String? _loiDdHoTen;
  String? _loiDdCccd;
  String? _loiDdNgaySinh;
  String? _loiPhong;
  String? _loiGui;
  bool _dangGui = false;
  bool _daGuiXong = false;

  @override
  void initState() {
    super.initState();
    final bd = widget.banDau;
    _hinhThuc = bd?.hinhThuc == 'O_GHEP' ? 'O_GHEP' : 'GIA_DINH';
    if (bd != null) {
      _phongId = bd.phongId;
      final daiDien = bd.daiDien;
      _hoTenDd.text = daiDien.hoTen;
      _cccdDd.text = daiDien.cccd;
      _ngaySinhDd.text = daiDien.ngaySinh ?? '';
      _sdtDd.text = daiDien.sdt ?? '';
      if (_hinhThuc == 'GIA_DINH') {
        for (final thanhVien in bd.thanhVien) {
          final dong = _DongThanhVien();
          dong.hoTen.text = thanhVien.hoTen;
          dong.cccd.text = thanhVien.cccd;
          dong.quanHe.text = thanhVien.quanHe ?? '';
          dong.ngaySinh.text = thanhVien.ngaySinh ?? '';
          dong.sdt.text = thanhVien.sdt ?? '';
          _thanhVien.add(dong);
        }
      }
    } else {
      final hdHopLe = widget.hopDongs.where((h) => h.conHieuLuc).toList();
      if (hdHopLe.isNotEmpty) {
        final uuTien = hdHopLe.firstWhere(
          (h) => h.trangThai == 'HIEU_LUC',
          orElse: () => hdHopLe.first,
        );
        _phongId = uuTien.phongId;
      }
    }
  }

  @override
  void dispose() {
    _hoTenDd.dispose();
    _cccdDd.dispose();
    _ngaySinhDd.dispose();
    _sdtDd.dispose();
    for (final dong in _thanhVien) {
      dong.dispose();
    }
    super.dispose();
  }

  List<HopDong> get _dsPhong {
    final daCo = <int>{};
    final ds = <HopDong>[];
    for (final h in widget.hopDongs) {
      if (!h.conHieuLuc) {
        continue;
      }
      if (daCo.add(h.phongId)) {
        ds.add(h);
      }
    }
    final bd = widget.banDau;
    if (bd != null && !daCo.contains(bd.phongId)) {
      ds.insert(
        0,
        HopDong(
          id: 0,
          phongId: bd.phongId,
          nguoiThueId: 0,
          soPhong: bd.soPhong,
          tenKhu: bd.tenKhu,
        ),
      );
    }
    return ds;
  }

  void _themThanhVien() {
    setState(() {
      _thanhVien.add(_DongThanhVien());
      _loiGui = null;
      _daGuiXong = false;
    });
  }

  void _xoaThanhVien(int viTri) {
    setState(() {
      final dong = _thanhVien.removeAt(viTri);
      dong.dispose();
      _loiGui = null;
      _daGuiXong = false;
    });
  }

  Future<void> _guiApi(
    String method,
    String path,
    Map<String, dynamic> body,
  ) async {
    if (method == 'PUT') {
      await ApiService.instance.put(path, body: body);
    } else {
      await ApiService.instance.post(path, body: body);
    }
  }

  Future<void> _gui() async {
    if (_dangGui) {
      return;
    }
    FocusScope.of(context).unfocus();

    final hoTenDd = _hoTenDd.text.trim();
    final cccdDd = _cccdDd.text.trim();
    final ngaySinhDd = _ngaySinhDd.text.trim();
    final sdtDd = _sdtDd.text.trim();

    String? loiHoTen = hoTenDd.isEmpty ? 'Vui lòng nhập họ tên' : null;
    String? loiCccd;
    if (cccdDd.isEmpty) {
      loiCccd = 'Vui lòng nhập CCCD';
    } else if (!laCccdHopLe(cccdDd)) {
      loiCccd = 'CCCD phải gồm 9 hoặc 12 chữ số';
    }
    final loiNgaySinh = laNgaySinhHopLe(ngaySinhDd)
        ? null
        : 'Ngày sinh không hợp lệ (YYYY-MM-DD)';

    final daGapCccd = <String>{};
    if (loiCccd == null) {
      daGapCccd.add(cccdDd);
    }

    final loiThanhVien = <int, _LoiThanhVien>{};
    if (_hinhThuc == 'GIA_DINH') {
      for (var i = 0; i < _thanhVien.length; i++) {
        final tv = _thanhVien[i];
        final ten = tv.hoTen.text.trim();
        final cccd = tv.cccd.text.trim();
        final ngaySinh = tv.ngaySinh.text.trim();
        final loi = _LoiThanhVien();
        if (ten.isEmpty) {
          loi.hoTen = 'Vui lòng nhập họ tên';
        }
        if (cccd.isEmpty) {
          loi.cccd = 'Vui lòng nhập CCCD';
        } else if (!laCccdHopLe(cccd)) {
          loi.cccd = 'CCCD phải gồm 9 hoặc 12 chữ số';
        } else if (daGapCccd.contains(cccd)) {
          loi.cccd = 'CCCD bị trùng trong khai báo';
        } else {
          daGapCccd.add(cccd);
        }
        if (!laNgaySinhHopLe(ngaySinh)) {
          loi.ngaySinh = 'Ngày sinh không hợp lệ (YYYY-MM-DD)';
        }
        loiThanhVien[i] = loi;
      }
    }

    final coLoiNhap = loiHoTen != null ||
        loiCccd != null ||
        loiNgaySinh != null ||
        loiThanhVien.values.any((x) => x.coLoi);
    final loiPhong = _phongId == null
        ? 'Bạn cần có hợp đồng thuê còn hiệu lực để khai báo lưu trú'
        : null;

    setState(() {
      _loiDdHoTen = loiHoTen;
      _loiDdCccd = loiCccd;
      _loiDdNgaySinh = loiNgaySinh;
      _loiPhong = loiPhong;
      _loiGui = null;
      _daGuiXong = false;
      for (var i = 0; i < _thanhVien.length; i++) {
        final loi = loiThanhVien[i] ?? _LoiThanhVien();
        _thanhVien[i].loiHoTen = loi.hoTen;
        _thanhVien[i].loiCccd = loi.cccd;
        _thanhVien[i].loiNgaySinh = loi.ngaySinh;
      }
    });
    if (coLoiNhap || loiPhong != null) {
      return;
    }

    final body = <String, dynamic>{
      'phong_id': _phongId,
      'hinh_thuc': _hinhThuc,
    };
    if (_hinhThuc == 'O_GHEP') {
      body['ho_ten'] = hoTenDd;
      body['cccd'] = cccdDd;
      if (ngaySinhDd.isNotEmpty) {
        body['ngay_sinh'] = ngaySinhDd;
      }
      if (sdtDd.isNotEmpty) {
        body['sdt'] = sdtDd;
      }
    } else {
      final daiDien = <String, dynamic>{
        'ho_ten': hoTenDd,
        'cccd': cccdDd,
      };
      if (ngaySinhDd.isNotEmpty) {
        daiDien['ngay_sinh'] = ngaySinhDd;
      }
      if (sdtDd.isNotEmpty) {
        daiDien['sdt'] = sdtDd;
      }
      body['dai_dien'] = daiDien;
      body['thanh_vien'] = _thanhVien.map((tv) {
        final muc = <String, dynamic>{
          'ho_ten': tv.hoTen.text.trim(),
          'cccd': tv.cccd.text.trim(),
        };
        final quanHe = tv.quanHe.text.trim();
        if (quanHe.isNotEmpty) {
          muc['quan_he'] = quanHe;
        }
        final ngaySinh = tv.ngaySinh.text.trim();
        if (ngaySinh.isNotEmpty) {
          muc['ngay_sinh'] = ngaySinh;
        }
        final sdt = tv.sdt.text.trim();
        if (sdt.isNotEmpty) {
          muc['sdt'] = sdt;
        }
        return muc;
      }).toList();
    }

    final banDau = widget.banDau;
    final method = banDau == null ? 'POST' : 'PUT';
    final path = banDau == null ? '/luu-tru' : '/luu-tru/${banDau.daiDien.id}';

    setState(() {
      _dangGui = true;
      _loiGui = null;
    });
    final hamGui = widget.gui ?? _guiApi;
    try {
      await hamGui(method, path, body);
      if (!mounted) {
        return;
      }
      if (Navigator.of(context).canPop()) {
        Navigator.of(context).pop(true);
      } else {
        setState(() {
          _daGuiXong = true;
          _loiGui = null;
        });
      }
    } on ApiException catch (loi) {
      if (!mounted) {
        return;
      }
      setState(() {
        _loiGui = loi.thongDiep;
      });
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(loi.thongDiep)),
      );
    } catch (_) {
      if (!mounted) {
        return;
      }
      const thongDiep =
          'Không gửi được khai báo. Vui lòng kiểm tra kết nối và thử lại.';
      setState(() {
        _loiGui = thongDiep;
      });
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text(thongDiep)),
      );
    } finally {
      if (mounted) {
        setState(() {
          _dangGui = false;
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final banDau = widget.banDau;
    final dsPhong = _dsPhong;
    final laGiaDinh = _hinhThuc == 'GIA_DINH';
    final lyDoCu = banDau?.lyDoTuChoi;
    return Scaffold(
      appBar: AppBar(
        title: Text(
          banDau == null
              ? 'Khai báo lưu trú mới'
              : 'Sửa khai báo lưu trú',
        ),
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.fromLTRB(16, 14, 16, 28),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              if (lyDoCu != null) ...[
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: AppColors.nguyHiemNen,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Text(
                    'Khai báo đã bị từ chối: $lyDoCu\n'
                    'Chỉnh sửa thông tin bên dưới rồi bấm gửi lại.',
                    style: const TextStyle(
                      fontSize: 12.5,
                      color: AppColors.nguyHiem,
                      height: 1.35,
                    ),
                  ),
                ),
                const SizedBox(height: 14),
              ],
              const Text(
                'Phòng đang thuê',
                style: TextStyle(fontSize: 13.5, fontWeight: FontWeight.w700),
              ),
              const SizedBox(height: 6),
              if (dsPhong.isEmpty)
                Container(
                  key: const Key('chua_co_hop_dong'),
                  width: double.infinity,
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: AppColors.canhBaoNen,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Text(
                    _loiPhong ??
                        'Chưa có hợp đồng thuê còn hiệu lực. Cần có hợp đồng '
                            'thuê để khai báo lưu trú tại phòng.',
                    style: const TextStyle(
                      fontSize: 12.5,
                      color: AppColors.canhBao,
                      height: 1.35,
                    ),
                  ),
                )
              else
                DropdownButtonFormField<int>(
                  key: const Key('chon_phong'),
                  initialValue: _phongId,
                  isExpanded: true,
                  decoration: InputDecoration(
                    isDense: true,
                    errorText: _loiPhong,
                  ),
                  items: dsPhong
                      .map(
                        (h) => DropdownMenuItem<int>(
                          value: h.phongId,
                          child: Text(
                            'Phòng ${h.soPhong} · ${h.tenKhu}'
                            '${h.trangThai.isEmpty || h.trangThai == 'HIEU_LUC' ? '' : ' (${h.nhanTrangThai})'}',
                            overflow: TextOverflow.ellipsis,
                          ),
                        ),
                      )
                      .toList(),
                  onChanged: (giaTri) => setState(() {
                    _phongId = giaTri;
                    _loiPhong = null;
                    _loiGui = null;
                    _daGuiXong = false;
                  }),
                ),
              const SizedBox(height: 16),
              const Text(
                'Hình thức lưu trú',
                style: TextStyle(fontSize: 13.5, fontWeight: FontWeight.w700),
              ),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 6,
                children: [
                  ChoiceChip(
                    key: const Key('hinh_thuc_gia_dinh'),
                    label: const Text('Gia đình'),
                    selected: laGiaDinh,
                    onSelected: (_) => setState(() {
                      _hinhThuc = 'GIA_DINH';
                      _loiGui = null;
                      _daGuiXong = false;
                    }),
                  ),
                  ChoiceChip(
                    key: const Key('hinh_thuc_o_ghep'),
                    label: const Text('Ở ghép'),
                    selected: !laGiaDinh,
                    onSelected: (_) => setState(() {
                      _hinhThuc = 'O_GHEP';
                      _loiGui = null;
                      _daGuiXong = false;
                    }),
                  ),
                ],
              ),
              const SizedBox(height: 6),
              Text(
                laGiaDinh
                    ? 'Đại diện hộ gia đình khai cho bản thân và các thành viên '
                        'cùng lưu trú. CCCD gồm 9 hoặc 12 chữ số.'
                    : 'Khai báo ở ghép chỉ gồm 1 người (bản thân), không kèm '
                        'thành viên. CCCD gồm 9 hoặc 12 chữ số.',
                style: const TextStyle(
                  fontSize: 12,
                  color: AppColors.chuMo,
                  height: 1.35,
                ),
              ),
              const SizedBox(height: 14),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(14),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        laGiaDinh ? 'Người đại diện' : 'Người khai (bản thân)',
                        style: const TextStyle(
                          fontSize: 14.5,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      const SizedBox(height: 10),
                      _oNhap(
                        khoa: const Key('dd_ho_ten'),
                        controller: _hoTenDd,
                        nhan: 'Họ và tên',
                        loi: _loiDdHoTen,
                      ),
                      const SizedBox(height: 10),
                      _oNhap(
                        khoa: const Key('dd_cccd'),
                        controller: _cccdDd,
                        nhan: 'Số CCCD',
                        goiY: '9 hoặc 12 chữ số',
                        loi: _loiDdCccd,
                        banPhim: TextInputType.number,
                        gioiHan: [
                          FilteringTextInputFormatter.digitsOnly,
                          LengthLimitingTextInputFormatter(12),
                        ],
                      ),
                      const SizedBox(height: 10),
                      _oNhap(
                        khoa: const Key('dd_ngay_sinh'),
                        controller: _ngaySinhDd,
                        nhan: 'Ngày sinh (không bắt buộc)',
                        goiY: '1990-05-10',
                        loi: _loiDdNgaySinh,
                      ),
                      const SizedBox(height: 10),
                      _oNhap(
                        khoa: const Key('dd_sdt'),
                        controller: _sdtDd,
                        nhan: 'Số điện thoại (không bắt buộc)',
                        goiY: '0901234567',
                        banPhim: TextInputType.phone,
                        gioiHan: [
                          FilteringTextInputFormatter.allow(RegExp(r'[0-9+\s.-]')),
                          LengthLimitingTextInputFormatter(15),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
              if (laGiaDinh) ...[
                const SizedBox(height: 16),
                Row(
                  children: [
                    const Expanded(
                      child: Text(
                        'Thành viên cùng lưu trú',
                        style: TextStyle(
                          fontSize: 14.5,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                    ),
                    TextButton.icon(
                      key: const Key('them_thanh_vien'),
                      onPressed: _themThanhVien,
                      icon: const Icon(Icons.person_add_alt_1, size: 18),
                      label: const Text('Thêm thành viên'),
                    ),
                  ],
                ),
                if (_thanhVien.isEmpty)
                  const Padding(
                    padding: EdgeInsets.only(top: 2, bottom: 4),
                    child: Text(
                      'Chưa có thành viên nào. Có thể chỉ khai báo người đại diện.',
                      style: TextStyle(fontSize: 12.5, color: AppColors.chuMo),
                    ),
                  )
                else
                  ...List.generate(_thanhVien.length, (i) {
                    final tv = _thanhVien[i];
                    return Padding(
                      padding: const EdgeInsets.only(top: 10),
                      child: Card(
                        child: Padding(
                          padding: const EdgeInsets.fromLTRB(14, 8, 14, 14),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Row(
                                children: [
                                  Expanded(
                                    child: Text(
                                      'Thành viên ${i + 1}',
                                      style: const TextStyle(
                                        fontSize: 13.5,
                                        fontWeight: FontWeight.w700,
                                      ),
                                    ),
                                  ),
                                  IconButton(
                                    key: Key('xoa_thanh_vien_$i'),
                                    tooltip: 'Xóa thành viên',
                                    onPressed: () => _xoaThanhVien(i),
                                    icon: const Icon(
                                      Icons.delete_outline,
                                      color: AppColors.nguyHiem,
                                    ),
                                  ),
                                ],
                              ),
                              _oNhap(
                                khoa: Key('tv_ho_ten_$i'),
                                controller: tv.hoTen,
                                nhan: 'Họ và tên',
                                loi: tv.loiHoTen,
                              ),
                              const SizedBox(height: 10),
                              _oNhap(
                                khoa: Key('tv_cccd_$i'),
                                controller: tv.cccd,
                                nhan: 'Số CCCD',
                                goiY: '9 hoặc 12 chữ số',
                                loi: tv.loiCccd,
                                banPhim: TextInputType.number,
                                gioiHan: [
                                  FilteringTextInputFormatter.digitsOnly,
                                  LengthLimitingTextInputFormatter(12),
                                ],
                              ),
                              const SizedBox(height: 10),
                              _oNhap(
                                khoa: Key('tv_quan_he_$i'),
                                controller: tv.quanHe,
                                nhan: 'Quan hệ với đại diện',
                                goiY: 'Vợ/Chồng, Con, Anh em…',
                              ),
                              const SizedBox(height: 10),
                              _oNhap(
                                khoa: Key('tv_ngay_sinh_$i'),
                                controller: tv.ngaySinh,
                                nhan: 'Ngày sinh (không bắt buộc)',
                                goiY: '1995-03-20',
                                loi: tv.loiNgaySinh,
                              ),
                              const SizedBox(height: 10),
                              _oNhap(
                                khoa: Key('tv_sdt_$i'),
                                controller: tv.sdt,
                                nhan: 'Số điện thoại (không bắt buộc)',
                                banPhim: TextInputType.phone,
                                gioiHan: [
                                  FilteringTextInputFormatter.allow(
                                      RegExp(r'[0-9+\s.-]')),
                                  LengthLimitingTextInputFormatter(15),
                                ],
                              ),
                            ],
                          ),
                        ),
                      ),
                    );
                  }),
              ],
              if (_loiGui != null) ...[
                const SizedBox(height: 14),
                Container(
                  key: const Key('loi_gui_luu_tru'),
                  width: double.infinity,
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: AppColors.nguyHiemNen,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Icon(Icons.error_outline,
                          size: 18, color: AppColors.nguyHiem),
                      const SizedBox(width: 8),
                      Expanded(
                        child: Text(
                          _loiGui!,
                          style: const TextStyle(
                            fontSize: 12.5,
                            color: AppColors.nguyHiem,
                            height: 1.35,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ],
              if (_daGuiXong) ...[
                const SizedBox(height: 14),
                Container(
                  key: const Key('thanh_cong_luu_tru'),
                  width: double.infinity,
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: AppColors.thanhCongNen,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Text(
                    banDau == null
                        ? 'Đã gửi khai báo lưu trú.'
                        : 'Đã gửi lại khai báo lưu trú.',
                    style: const TextStyle(
                      fontSize: 12.5,
                      color: AppColors.thanhCong,
                    ),
                  ),
                ),
              ],
              const SizedBox(height: 16),
              FilledButton.icon(
                key: const Key('gui_luu_tru'),
                onPressed: _dangGui ? null : _gui,
                icon: _dangGui
                    ? const SizedBox(
                        width: 18,
                        height: 18,
                        child: CircularProgressIndicator(
                          strokeWidth: 2,
                          color: Colors.white,
                        ),
                      )
                    : const Icon(Icons.send),
                label: Text(
                  banDau == null ? 'Gửi khai báo' : 'Gửi lại khai báo',
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _oNhap({
    required Key khoa,
    required TextEditingController controller,
    required String nhan,
    String? goiY,
    String? loi,
    TextInputType? banPhim,
    List<TextInputFormatter>? gioiHan,
  }) {
    return TextField(
      key: khoa,
      controller: controller,
      keyboardType: banPhim,
      inputFormatters: gioiHan,
      decoration: InputDecoration(
        isDense: true,
        labelText: nhan,
        hintText: goiY,
        errorText: loi,
      ),
    );
  }
}

class _DongThanhVien {
  final hoTen = TextEditingController();
  final cccd = TextEditingController();
  final quanHe = TextEditingController();
  final ngaySinh = TextEditingController();
  final sdt = TextEditingController();
  String? loiHoTen;
  String? loiCccd;
  String? loiNgaySinh;

  void dispose() {
    hoTen.dispose();
    cccd.dispose();
    quanHe.dispose();
    ngaySinh.dispose();
    sdt.dispose();
  }
}

class _LoiThanhVien {
  String? hoTen;
  String? cccd;
  String? ngaySinh;

  bool get coLoi => hoTen != null || cccd != null || ngaySinh != null;
}
