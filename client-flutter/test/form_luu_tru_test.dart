import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:rental_client/core/api_exception.dart';
import 'package:rental_client/models/hop_dong.dart';
import 'package:rental_client/models/luu_tru.dart';
import 'package:rental_client/models/phong.dart';
import 'package:rental_client/ui/screens/luu_tru_screen.dart';
import 'package:rental_client/ui/theme.dart';
import 'package:rental_client/ui/widgets/bo_suu_tap_anh.dart';

/// Kiểm thử widget Form khai báo lưu trú (C1) và bộ sưu tập ảnh phòng (C6)
/// không cần mạng: truyền hàm `gui` giả để bắt request.
void main() {
  HopDong hopDong({
    int id = 1,
    int phongId = 2,
    String soPhong = '102',
    String tenKhu = 'Khu A',
    String trangThai = 'HIEU_LUC',
  }) {
    return HopDong(
      id: id,
      phongId: phongId,
      nguoiThueId: 3,
      trangThai: trangThai,
      soPhong: soPhong,
      tenKhu: tenKhu,
      diaChi: '12/5 Nguyễn Xí',
    );
  }

  Future<void> moForm(WidgetTester tester, Widget home) async {
    tester.view.physicalSize = const Size(1000, 2800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    await tester.pumpWidget(MaterialApp(theme: taoTheme(), home: home));
    await tester.pump();
  }

  Future<void> bam(WidgetTester tester, Finder finder) async {
    await tester.ensureVisible(finder);
    await tester.pump();
    await tester.tap(finder);
    await tester.pump();
  }

  Future<void> dienDaiDien(
    WidgetTester tester, {
    String hoTen = 'Nguyễn Văn A',
    String cccd = '079090000201',
    String ngaySinh = '1990-05-10',
    String sdt = '0901234567',
  }) async {
    await tester.enterText(find.byKey(const Key('dd_ho_ten')), hoTen);
    await tester.enterText(find.byKey(const Key('dd_cccd')), cccd);
    if (ngaySinh.isNotEmpty) {
      await tester.enterText(find.byKey(const Key('dd_ngay_sinh')), ngaySinh);
    }
    if (sdt.isNotEmpty) {
      await tester.enterText(find.byKey(const Key('dd_sdt')), sdt);
    }
  }

  testWidgets('Form báo lỗi bắt buộc và CCCD/ngày sinh sai, không gọi API',
      (tester) async {
    final dsGoi = <Map<String, dynamic>>[];
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: [hopDong()],
        gui: (method, path, body) async {
          dsGoi.add({'method': method, 'path': path, 'body': body});
        },
      ),
    );

    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    expect(find.text('Vui lòng nhập họ tên'), findsOneWidget);
    expect(find.text('Vui lòng nhập CCCD'), findsOneWidget);
    expect(dsGoi, isEmpty);

    await tester.enterText(find.byKey(const Key('dd_ho_ten')), 'Nguyễn Văn A');
    await tester.enterText(find.byKey(const Key('dd_cccd')), '12345');
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    expect(find.text('CCCD phải gồm 9 hoặc 12 chữ số'), findsOneWidget);
    expect(dsGoi, isEmpty);

    await tester.enterText(find.byKey(const Key('dd_cccd')), '079090000201');
    await tester.enterText(find.byKey(const Key('dd_ngay_sinh')), '1990-13-40');
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    expect(find.text('Ngày sinh không hợp lệ (YYYY-MM-DD)'), findsOneWidget);
    expect(dsGoi, isEmpty);

    await tester.enterText(find.byKey(const Key('dd_ngay_sinh')), '1990-05-10');
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    expect(dsGoi.length, 1);
  });

  testWidgets('Form chặn CCCD trùng trong khai báo gia đình', (tester) async {
    final dsGoi = <Map<String, dynamic>>[];
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: [hopDong()],
        gui: (method, path, body) async {
          dsGoi.add({'method': method, 'path': path, 'body': body});
        },
      ),
    );

    await dienDaiDien(tester);
    await bam(tester, find.byKey(const Key('them_thanh_vien')));
    await tester.enterText(find.byKey(const Key('tv_ho_ten_0')), 'Trần Thị B');
    await tester.enterText(find.byKey(const Key('tv_cccd_0')), '079090000201');
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    expect(find.text('CCCD bị trùng trong khai báo'), findsOneWidget);
    expect(dsGoi, isEmpty);

    await tester.enterText(find.byKey(const Key('tv_cccd_0')), '079090000202');
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    expect(dsGoi.length, 1);
    final body = dsGoi.single['body'] as Map<String, dynamic>;
    expect(body['hinh_thuc'], 'GIA_DINH');
    expect((body['thanh_vien'] as List).single['cccd'], '079090000202');
  });

  testWidgets('Form gửi POST /luu-tru cho gia đình gồm đại diện và 2 thành viên',
      (tester) async {
    final dsGoi = <Map<String, dynamic>>[];
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: [hopDong()],
        gui: (method, path, body) async {
          dsGoi.add({'method': method, 'path': path, 'body': body});
        },
      ),
    );

    await dienDaiDien(tester);

    await bam(tester, find.byKey(const Key('them_thanh_vien')));
    await tester.enterText(find.byKey(const Key('tv_ho_ten_0')), 'Trần Thị B');
    await tester.enterText(find.byKey(const Key('tv_cccd_0')), '079090000202');
    await tester.enterText(find.byKey(const Key('tv_quan_he_0')), 'Vợ');
    await tester.enterText(
        find.byKey(const Key('tv_ngay_sinh_0')), '1992-03-04');
    await tester.enterText(find.byKey(const Key('tv_sdt_0')), '0907654321');

    await bam(tester, find.byKey(const Key('them_thanh_vien')));
    await tester.enterText(find.byKey(const Key('tv_ho_ten_1')), 'Nguyễn Văn C');
    await tester.enterText(find.byKey(const Key('tv_cccd_1')), '079090000203');

    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    await tester.pumpAndSettle();

    expect(dsGoi.length, 1);
    expect(dsGoi.single['method'], 'POST');
    expect(dsGoi.single['path'], '/luu-tru');
    final body = dsGoi.single['body'] as Map<String, dynamic>;
    expect(body['phong_id'], 2);
    expect(body['hinh_thuc'], 'GIA_DINH');
    expect(body['dai_dien'], {
      'ho_ten': 'Nguyễn Văn A',
      'cccd': '079090000201',
      'ngay_sinh': '1990-05-10',
      'sdt': '0901234567',
    });
    final thanhVien = body['thanh_vien'] as List;
    expect(thanhVien.length, 2);
    expect(thanhVien[0], {
      'ho_ten': 'Trần Thị B',
      'cccd': '079090000202',
      'quan_he': 'Vợ',
      'ngay_sinh': '1992-03-04',
      'sdt': '0907654321',
    });
    expect(thanhVien[1], {
      'ho_ten': 'Nguyễn Văn C',
      'cccd': '079090000203',
    });
    expect(find.byKey(const Key('thanh_cong_luu_tru')), findsOneWidget);
    expect(find.text('Đã gửi khai báo lưu trú.'), findsOneWidget);
  });

  testWidgets('Form gửi POST /luu-tru cho ở ghép không kèm thành viên',
      (tester) async {
    final dsGoi = <Map<String, dynamic>>[];
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: [hopDong()],
        gui: (method, path, body) async {
          dsGoi.add({'method': method, 'path': path, 'body': body});
        },
      ),
    );

    await bam(tester, find.byKey(const Key('hinh_thuc_o_ghep')));
    expect(find.byKey(const Key('them_thanh_vien')), findsNothing);
    expect(find.text('Người khai (bản thân)'), findsOneWidget);

    await dienDaiDien(
      tester,
      hoTen: 'Lê Văn B',
      cccd: '079090000204',
      ngaySinh: '',
      sdt: '',
    );
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    await tester.pumpAndSettle();

    expect(dsGoi.length, 1);
    expect(dsGoi.single['method'], 'POST');
    expect(dsGoi.single['path'], '/luu-tru');
    final body = dsGoi.single['body'] as Map<String, dynamic>;
    expect(body['phong_id'], 2);
    expect(body['hinh_thuc'], 'O_GHEP');
    expect(body['ho_ten'], 'Lê Văn B');
    expect(body['cccd'], '079090000204');
    expect(body.containsKey('ngay_sinh'), isFalse);
    expect(body.containsKey('sdt'), isFalse);
    expect(body.containsKey('dai_dien'), isFalse);
    expect(body.containsKey('thanh_vien'), isFalse);
  });

  testWidgets('Form sửa nhóm bị từ chối rồi gửi lại bằng PUT /luu-tru/:id',
      (tester) async {
    final dsGoi = <Map<String, dynamic>>[];
    final banDau = LuuTru(
      nhomKhai: 'gd-abc123',
      hinhThuc: 'GIA_DINH',
      phongId: 2,
      soPhong: '102',
      tenKhu: 'Khu A',
      banGhi: [
        NguoiLuuTru(
          id: 11,
          nguoiThueId: 3,
          phongId: 2,
          nhomKhai: 'gd-abc123',
          hinhThuc: 'GIA_DINH',
          vaiTro: 'DAI_DIEN',
          hoTen: 'Nguyễn Văn A',
          cccd: '079090000201',
          ngaySinh: '1990-05-10',
          sdt: '0901234567',
          trangThai: 'TU_CHOI',
          lyDoTuChoi: 'Ảnh CCCD mờ',
        ),
        NguoiLuuTru(
          id: 12,
          nguoiThueId: 3,
          phongId: 2,
          nhomKhai: 'gd-abc123',
          hinhThuc: 'GIA_DINH',
          vaiTro: 'THANH_VIEN',
          hoTen: 'Trần Thị B',
          cccd: '079090000202',
          quanHe: 'Vợ',
          trangThai: 'TU_CHOI',
          lyDoTuChoi: 'Ảnh CCCD mờ',
        ),
      ],
    );

    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: const [],
        banDau: banDau,
        gui: (method, path, body) async {
          dsGoi.add({'method': method, 'path': path, 'body': body});
        },
      ),
    );

    expect(find.textContaining('Khai báo đã bị từ chối: Ảnh CCCD mờ'),
        findsOneWidget);
    expect(find.text('Gửi lại khai báo'), findsOneWidget);
    expect(find.byKey(const Key('chua_co_hop_dong')), findsNothing);
    expect(
      tester.widget<TextField>(find.byKey(const Key('dd_ho_ten'))).controller!.text,
      'Nguyễn Văn A',
    );
    expect(
      tester.widget<TextField>(find.byKey(const Key('tv_ho_ten_0'))).controller!.text,
      'Trần Thị B',
    );
    expect(
      tester.widget<TextField>(find.byKey(const Key('tv_quan_he_0'))).controller!.text,
      'Vợ',
    );

    await bam(tester, find.byKey(const Key('them_thanh_vien')));
    await tester.enterText(find.byKey(const Key('tv_ho_ten_1')), 'Nguyễn Văn C');
    await tester.enterText(find.byKey(const Key('tv_cccd_1')), '079090000203');
    await bam(tester, find.byKey(const Key('xoa_thanh_vien_0')));

    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    await tester.pumpAndSettle();

    expect(dsGoi.length, 1);
    expect(dsGoi.single['method'], 'PUT');
    expect(dsGoi.single['path'], '/luu-tru/11');
    final body = dsGoi.single['body'] as Map<String, dynamic>;
    expect(body['phong_id'], 2);
    expect(body['hinh_thuc'], 'GIA_DINH');
    expect((body['dai_dien'] as Map)['cccd'], '079090000201');
    final thanhVien = body['thanh_vien'] as List;
    expect(thanhVien.length, 1);
    expect(thanhVien[0]['ho_ten'], 'Nguyễn Văn C');
    expect(thanhVien[0]['cccd'], '079090000203');
    expect(find.text('Đã gửi lại khai báo lưu trú.'), findsOneWidget);
  });

  testWidgets('Form hiện lỗi API trong khung lỗi và SnackBar, cho gửi lại',
      (tester) async {
    var soLan = 0;
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: [hopDong()],
        gui: (method, path, body) async {
          soLan++;
          throw const ApiException(
            'CCCD 079090000201 đã có trong khai báo đang chờ duyệt.',
          );
        },
      ),
    );

    await dienDaiDien(tester);
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    await tester.pumpAndSettle();

    expect(soLan, 1);
    final khungLoi = find.byKey(const Key('loi_gui_luu_tru'));
    expect(khungLoi, findsOneWidget);
    expect(
      find.descendant(
        of: khungLoi,
        matching: find.text(
          'CCCD 079090000201 đã có trong khai báo đang chờ duyệt.',
        ),
      ),
      findsOneWidget,
    );
    expect(find.byType(SnackBar), findsOneWidget);
    expect(find.byKey(const Key('thanh_cong_luu_tru')), findsNothing);
    final nut = tester.widget<FilledButton>(
      find.byKey(const Key('gui_luu_tru')),
    );
    expect(nut.onPressed, isNotNull);

    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    await tester.pumpAndSettle();
    expect(soLan, 2);
  });

  testWidgets('Form báo lỗi mất kết nối khi gửi thất bại không phải ApiException',
      (tester) async {
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: [hopDong()],
        gui: (method, path, body) async {
          throw StateError('mất mạng');
        },
      ),
    );

    await dienDaiDien(tester);
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    await tester.pumpAndSettle();

    expect(
      find.text(
        'Không gửi được khai báo. Vui lòng kiểm tra kết nối và thử lại.',
      ),
      findsWidgets,
    );
  });

  testWidgets('Form báo cần hợp đồng khi chưa có hợp đồng thuê', (tester) async {
    final dsGoi = <Map<String, dynamic>>[];
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: const [],
        gui: (method, path, body) async {
          dsGoi.add({'method': method, 'path': path, 'body': body});
        },
      ),
    );

    expect(find.byKey(const Key('chua_co_hop_dong')), findsOneWidget);
    await dienDaiDien(tester);
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    expect(
      find.text('Bạn cần có hợp đồng thuê còn hiệu lực để khai báo lưu trú'),
      findsOneWidget,
    );
    expect(dsGoi, isEmpty);
  });

  testWidgets('Form chỉ cho chọn phòng có hợp đồng còn hiệu lực', (tester) async {
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: [
          hopDong(id: 1, phongId: 2, soPhong: '102', trangThai: 'DA_CHAM_DUT'),
          hopDong(id: 2, phongId: 3, soPhong: '103', trangThai: 'HET_HAN'),
          hopDong(id: 3, phongId: 4, soPhong: '104', trangThai: 'CHO_CHAM_DUT'),
          hopDong(id: 4, phongId: 5, soPhong: '105', trangThai: 'HIEU_LUC'),
        ],
      ),
    );

    expect(find.byKey(const Key('chua_co_hop_dong')), findsNothing);
    expect(find.byKey(const Key('chon_phong')), findsOneWidget);
    // Phòng của hợp đồng DA_CHAM_DUT/HET_HAN không có trong dropdown.
    await tester.tap(find.byKey(const Key('chon_phong')));
    await tester.pumpAndSettle();
    expect(find.textContaining('Phòng 102'), findsNothing);
    expect(find.textContaining('Phòng 103'), findsNothing);
    expect(find.textContaining('Phòng 104'), findsWidgets);
    expect(find.textContaining('Phòng 105'), findsWidgets);
  });

  testWidgets('Form chỉ có hợp đồng đã kết thúc/hết hạn thì báo chưa có hợp đồng',
      (tester) async {
    final dsGoi = <Map<String, dynamic>>[];
    await moForm(
      tester,
      FormKhaiBaoLuuTru(
        hopDongs: [
          hopDong(id: 1, phongId: 2, trangThai: 'DA_CHAM_DUT'),
          hopDong(id: 2, phongId: 3, soPhong: '103', trangThai: 'HET_HAN'),
        ],
        gui: (method, path, body) async {
          dsGoi.add({'method': method, 'path': path, 'body': body});
        },
      ),
    );

    expect(find.byKey(const Key('chua_co_hop_dong')), findsOneWidget);
    expect(find.byKey(const Key('chon_phong')), findsNothing);
    expect(find.textContaining('Phòng 102'), findsNothing);
    await dienDaiDien(tester);
    await bam(tester, find.byKey(const Key('gui_luu_tru')));
    expect(dsGoi, isEmpty);
  });

  group('BoSuuTapAnh', () {
    Future<void> moAnh(WidgetTester tester, Widget widget) async {
      tester.view.physicalSize = const Size(800, 1200);
      tester.view.devicePixelRatio = 1;
      addTearDown(tester.view.resetPhysicalSize);
      addTearDown(tester.view.resetDevicePixelRatio);
      await tester.pumpWidget(
        MaterialApp(
          theme: taoTheme(),
          home: Scaffold(
            body: Padding(padding: const EdgeInsets.all(16), child: widget),
          ),
        ),
      );
      await tester.pump();
    }

    testWidgets('vuốt ngang đổi ảnh và cập nhật bộ đếm 1/n', (tester) async {
      await moAnh(
        tester,
        const BoSuuTapAnh(
          dsAnh: [
            AnhPhong(id: 1, url: 'https://example.com/a1.jpg', laDaiDien: true, thuTu: 1),
            AnhPhong(id: 2, url: 'https://example.com/a2.jpg', thuTu: 2),
            AnhPhong(id: 3, url: 'https://example.com/a3.jpg', thuTu: 3),
          ],
        ),
      );

      expect(find.text('1/3'), findsOneWidget);
      await tester.drag(find.byType(PageView), const Offset(-700, 0));
      await tester.pumpAndSettle();
      expect(find.text('2/3'), findsOneWidget);
      await tester.drag(find.byType(PageView), const Offset(-700, 0));
      await tester.pumpAndSettle();
      expect(find.text('3/3'), findsOneWidget);
    });

    testWidgets('một ảnh thì không hiện bộ đếm', (tester) async {
      await moAnh(
        tester,
        const BoSuuTapAnh(
          dsAnh: [
            AnhPhong(id: 1, url: 'https://example.com/a1.jpg', laDaiDien: true),
          ],
        ),
      );
      expect(find.text('1/1'), findsNothing);
      expect(find.byType(PageView), findsOneWidget);
    });

    testWidgets('không có ảnh thì hiện thông điệp rỗng', (tester) async {
      await moAnh(tester, const BoSuuTapAnh(dsAnh: []));
      expect(find.text('Chưa có ảnh'), findsOneWidget);
      expect(find.byType(PageView), findsNothing);

      await moAnh(
        tester,
        const BoSuuTapAnh(
          dsAnh: [AnhPhong(id: 1, url: '   ')],
          thongDiepRong: 'Phòng chưa cập nhật ảnh',
        ),
      );
      expect(find.text('Phòng chưa cập nhật ảnh'), findsOneWidget);
    });
  });
}
