import 'package:flutter_test/flutter_test.dart';
import 'package:rental_client/models/luu_tru.dart';

/// Kiểm thử mô hình khai báo lưu trú (GET/POST/PUT /luu-tru) không cần mạng.
void main() {
  group('Kiểm tra dữ liệu nhập', () {
    test('laCccdHopLe chỉ nhận đúng 9 hoặc 12 chữ số', () {
      expect(laCccdHopLe('079090000001'), isTrue);
      expect(laCccdHopLe('079090000201'), isTrue);
      expect(laCccdHopLe(' 123456789 '), isTrue);
      expect(laCccdHopLe('12345678'), isFalse);
      expect(laCccdHopLe('1234567890'), isFalse);
      expect(laCccdHopLe('1234567890123'), isFalse);
      expect(laCccdHopLe('07909000000A'), isFalse);
      expect(laCccdHopLe(''), isFalse);
      expect(laCccdHopLe(null), isFalse);
    });

    test('laNgaySinhHopLe chấp nhận rỗng và ngày YYYY-MM-DD có thật', () {
      expect(laNgaySinhHopLe(''), isTrue);
      expect(laNgaySinhHopLe(null), isTrue);
      expect(laNgaySinhHopLe('1990-05-10'), isTrue);
      expect(laNgaySinhHopLe('2000-02-29'), isTrue);
      expect(laNgaySinhHopLe('1990-5-10'), isFalse);
      expect(laNgaySinhHopLe('1990-02-30'), isFalse);
      expect(laNgaySinhHopLe('10/05/1990'), isFalse);
      expect(laNgaySinhHopLe('khong-phai-ngay'), isFalse);
    });
  });

  group('NguoiLuuTru', () {
    test('đọc JSON thật từ GET /luu-tru/cua-toi', () {
      final nguoi = NguoiLuuTru.tuJson({
        'id': 7,
        'nguoi_thue_id': 3,
        'phong_id': 5,
        'nhom_khai': 'gd-0123456789ab',
        'hinh_thuc': 'GIA_DINH',
        'vai_tro': 'DAI_DIEN',
        'ho_ten': 'Nguyễn Văn A',
        'cccd': '079090000201',
        'ngay_sinh': '1990-05-10',
        'sdt': '0901234567',
        'quan_he': null,
        'trang_thai': 'TU_CHOI',
        'ly_do_tu_choi': 'CCCD không rõ',
        'nguoi_duyet_id': 2,
        'duyet_luc': '2026-12-01T03:00:00.000Z',
        'tao_luc': '2026-11-30T02:00:00.000Z',
        'cap_nhat_luc': '2026-12-01T03:00:00.000Z',
        'so_phong': '105',
        'khu_tro_id': 1,
        'ten_khu': 'Khu trọ 555 Bình Thạnh',
        'khu_vuc': 'Bình Thạnh',
        'ten_nguoi_duyet': 'Trần Chủ Trọ',
      });
      expect(nguoi.id, 7);
      expect(nguoi.phongId, 5);
      expect(nguoi.nhomKhai, 'gd-0123456789ab');
      expect(nguoi.laDaiDien, isTrue);
      expect(nguoi.nhanVaiTro, 'Đại diện');
      expect(nguoi.nhanTrangThai, 'Bị từ chối');
      expect(nguoi.nhanHinhThuc, 'Gia đình');
      expect(nguoi.biTuChoi, isTrue);
      expect(nguoi.choDuyet, isFalse);
      expect(nguoi.lyDoTuChoi, 'CCCD không rõ');
      expect(nguoi.duyetLuc, isNotNull);
      expect(nguoi.taoLuc, isNotNull);
      expect(nguoi.soPhong, '105');
      expect(nguoi.tenKhu, 'Khu trọ 555 Bình Thạnh');
      expect(nguoi.tenNguoiDuyet, 'Trần Chủ Trọ');
    });

    test('nhãn vai trò và trạng thái tiếng Việt', () {
      NguoiLuuTru tao(String vaiTro, String trangThai) => NguoiLuuTru.tuJson({
            'id': 1,
            'nguoi_thue_id': 3,
            'phong_id': 5,
            'nhom_khai': 'og-0123456789ab',
            'hinh_thuc': 'O_GHEP',
            'vai_tro': vaiTro,
            'ho_ten': 'Lê Văn B',
            'cccd': '079090000202',
            'trang_thai': trangThai,
          });

      expect(tao('THANH_VIEN', 'CHO_DUYET').nhanVaiTro, 'Thành viên');
      expect(tao('BAN_THAN', 'DA_DUYET').nhanVaiTro, 'Bản thân');
      expect(tao('BAN_THAN', 'DA_DUYET').nhanTrangThai, 'Đã duyệt');
      expect(tao('BAN_THAN', 'DA_DUYET').nhanHinhThuc, 'Ở ghép');
      expect(tao('BAN_THAN', 'DA_ROI').nhanTrangThai, 'Đã ngừng lưu trú');
      expect(tao('BAN_THAN', 'DA_ROI').daRoi, isTrue);
      expect(tao('BAN_THAN', 'DA_DUYET').laDaiDien, isTrue);
      expect(tao('THANH_VIEN', 'CHO_DUYET').laDaiDien, isFalse);
      expect(tao('THANH_VIEN', 'CHO_DUYET').nhanTrangThai, 'Chờ duyệt');
    });

    test('chuẩn hoá ngày sinh: YYYY-MM-DD giữ nguyên, ISO timestamp quy về ngày giờ Việt Nam', () {
      NguoiLuuTru docNgaySinh(dynamic giaTri) => NguoiLuuTru.tuJson({
            'id': 1,
            'nguoi_thue_id': 3,
            'phong_id': 5,
            'nhom_khai': 'gd-0123456789ab',
            'hinh_thuc': 'GIA_DINH',
            'vai_tro': 'DAI_DIEN',
            'ho_ten': 'Nguyễn Văn A',
            'cccd': '079090000201',
            'ngay_sinh': giaTri,
            'trang_thai': 'TU_CHOI',
          });

      expect(docNgaySinh('1990-05-10').ngaySinh, '1990-05-10');
      // Backend cũ trả ISO: 17:00Z ngày 11 là 00:00 ngày 12 giờ Việt Nam (UTC+7).
      expect(docNgaySinh('1998-03-11T17:00:00.000Z').ngaySinh, '1998-03-12');
      expect(docNgaySinh('1990-05-10T00:00:00.000Z').ngaySinh, '1990-05-10');
      expect(docNgaySinh(null).ngaySinh, isNull);
      expect(docNgaySinh('').ngaySinh, isNull);
    });
  });

  group('LuuTru.tuDanhSach', () {
    NguoiLuuTru dong({
      required int id,
      required String nhom,
      required String vaiTro,
      required String trangThai,
      int phongId = 5,
      String? lyDo,
      String? tenDuyet,
      String hinhThuc = 'GIA_DINH',
    }) {
      return NguoiLuuTru(
        id: id,
        nguoiThueId: 3,
        phongId: phongId,
        nhomKhai: nhom,
        hinhThuc: hinhThuc,
        vaiTro: vaiTro,
        hoTen: 'Người $id',
        cccd: '07909000${id.toString().padLeft(4, '0')}',
        trangThai: trangThai,
        lyDoTuChoi: lyDo,
        tenNguoiDuyet: tenDuyet,
        soPhong: '105',
        tenKhu: 'Khu A',
      );
    }

    test('gom nhóm theo nhóm_khai + phòng, đưa đại diện lên đầu', () {
      final ds = LuuTru.tuDanhSach([
        dong(id: 12, nhom: 'gd-aaa', vaiTro: 'THANH_VIEN', trangThai: 'CHO_DUYET'),
        dong(id: 10, nhom: 'gd-aaa', vaiTro: 'DAI_DIEN', trangThai: 'CHO_DUYET'),
        dong(id: 11, nhom: 'gd-aaa', vaiTro: 'THANH_VIEN', trangThai: 'CHO_DUYET'),
        dong(id: 20, nhom: 'og-bbb', vaiTro: 'BAN_THAN', trangThai: 'TU_CHOI',
            hinhThuc: 'O_GHEP', phongId: 6, lyDo: 'Sai CCCD'),
      ]);
      expect(ds.length, 2);

      final gd = ds.first;
      expect(gd.nhomKhai, 'gd-aaa');
      expect(gd.hinhThuc, 'GIA_DINH');
      expect(gd.nhanHinhThuc, 'Gia đình');
      expect(gd.daiDien.id, 10);
      expect(gd.thanhVien.map((x) => x.id).toList(), [11, 12]);
      expect(gd.coTheSua, isTrue);
      expect(gd.maTrangThai, 'CHO_DUYET');
      expect(gd.nhanTrangThai, 'Chờ duyệt');
      expect(gd.lyDoTuChoi, isNull);

      final og = ds.last;
      expect(og.nhomKhai, 'og-bbb');
      expect(og.hinhThuc, 'O_GHEP');
      expect(og.nhanHinhThuc, 'Ở ghép');
      expect(og.daiDien.id, 20);
      expect(og.thanhVien, isEmpty);
      expect(og.coTheSua, isTrue);
      expect(og.maTrangThai, 'TU_CHOI');
      expect(og.nhanTrangThai, 'Bị từ chối');
      expect(og.lyDoTuChoi, 'Sai CCCD');
      expect(og.soPhong, '105');
    });

    test('không cho sửa khi có dòng đã duyệt/đã rời', () {
      final daDuyet = LuuTru.tuDanhSach([
        dong(id: 1, nhom: 'gd-1', vaiTro: 'DAI_DIEN', trangThai: 'DA_DUYET',
            tenDuyet: 'Trần Chủ Trọ'),
        dong(id: 2, nhom: 'gd-1', vaiTro: 'THANH_VIEN', trangThai: 'DA_DUYET'),
      ]).single;
      expect(daDuyet.coTheSua, isFalse);
      expect(daDuyet.maTrangThai, 'DA_DUYET');
      expect(daDuyet.nhanTrangThai, 'Đã duyệt');
      expect(daDuyet.tenNguoiDuyet, 'Trần Chủ Trọ');

      final coNguoiRoi = LuuTru.tuDanhSach([
        dong(id: 3, nhom: 'gd-2', vaiTro: 'DAI_DIEN', trangThai: 'DA_DUYET'),
        dong(id: 4, nhom: 'gd-2', vaiTro: 'THANH_VIEN', trangThai: 'DA_ROI'),
      ]).single;
      expect(coNguoiRoi.coTheSua, isFalse);

      final tatCaDaRoi = LuuTru.tuDanhSach([
        dong(id: 5, nhom: 'gd-3', vaiTro: 'DAI_DIEN', trangThai: 'DA_ROI'),
        dong(id: 6, nhom: 'gd-3', vaiTro: 'THANH_VIEN', trangThai: 'DA_ROI'),
      ]).single;
      expect(tatCaDaRoi.maTrangThai, 'DA_ROI');
      expect(tatCaDaRoi.nhanTrangThai, 'Đã ngừng lưu trú');

      final honHop = LuuTru.tuDanhSach([
        dong(id: 7, nhom: 'gd-4', vaiTro: 'DAI_DIEN', trangThai: 'DA_DUYET'),
        dong(id: 8, nhom: 'gd-4', vaiTro: 'THANH_VIEN', trangThai: 'TU_CHOI',
            lyDo: 'Thiếu giấy tờ'),
      ]).single;
      expect(honHop.coTheSua, isFalse);
      expect(honHop.maTrangThai, 'TU_CHOI');
      expect(honHop.lyDoTuChoi, 'Thiếu giấy tờ');
    });
  });
}
