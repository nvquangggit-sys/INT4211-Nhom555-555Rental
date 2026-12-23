import 'package:flutter/material.dart';

import '../../models/phong.dart';
import '../widgets/anh_mang.dart';

/// Bộ sưu tập ảnh phòng: vuốt ngang (`PageView`), chấm chỉ báo trang và bộ
/// đếm `1/n`. Không có ảnh nào thì hiện khung rỗng "Chưa có ảnh".
class BoSuuTapAnh extends StatefulWidget {
  const BoSuuTapAnh({
    super.key,
    required this.dsAnh,
    this.chieuCao = 220,
    this.boGoc = 18,
    this.thongDiepRong = 'Chưa có ảnh',
  });

  final List<AnhPhong> dsAnh;
  final double chieuCao;
  final double boGoc;
  final String thongDiepRong;

  @override
  State<BoSuuTapAnh> createState() => _BoSuuTapAnhState();
}

class _BoSuuTapAnhState extends State<BoSuuTapAnh> {
  final PageController _dieuKhien = PageController();
  int _trang = 0;

  @override
  void didUpdateWidget(covariant BoSuuTapAnh oldWidget) {
    super.didUpdateWidget(oldWidget);
    final cu = oldWidget.dsAnh.where((a) => a.url.trim().isNotEmpty).length;
    final moi = widget.dsAnh.where((a) => a.url.trim().isNotEmpty).length;
    if (cu != moi && _trang >= moi) {
      _trang = moi == 0 ? 0 : moi - 1;
    }
  }

  @override
  void dispose() {
    _dieuKhien.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final ds = widget.dsAnh.where((a) => a.url.trim().isNotEmpty).toList();
    if (ds.isEmpty) {
      return AnhMang(
        url: null,
        chieuCao: widget.chieuCao,
        boGoc: widget.boGoc,
        thongDiepRong: widget.thongDiepRong,
      );
    }
    final coNhieuAnh = ds.length > 1;
    return SizedBox(
      height: widget.chieuCao,
      child: ClipRRect(
        borderRadius: BorderRadius.circular(widget.boGoc),
        child: Stack(
          fit: StackFit.expand,
          children: [
            PageView.builder(
              controller: _dieuKhien,
              itemCount: ds.length,
              onPageChanged: (trang) => setState(() {
                _trang = trang;
              }),
              itemBuilder: (context, chiSo) => AnhMang(
                url: ds[chiSo].url,
                chieuCao: widget.chieuCao,
                boGoc: 0,
                thongDiepRong: widget.thongDiepRong,
              ),
            ),
            if (coNhieuAnh)
              Positioned(
                top: 10,
                right: 10,
                child: Container(
                  padding:
                      const EdgeInsets.symmetric(horizontal: 9, vertical: 4),
                  decoration: BoxDecoration(
                    color: Colors.black.withValues(alpha: 0.55),
                    borderRadius: BorderRadius.circular(14),
                  ),
                  child: Text(
                    '${_trang + 1}/${ds.length}',
                    style: const TextStyle(
                      color: Colors.white,
                      fontSize: 12,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ),
              ),
            if (coNhieuAnh)
              Positioned(
                left: 0,
                right: 0,
                bottom: 10,
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: List.generate(ds.length, (i) {
                    final chon = i == _trang;
                    return AnimatedContainer(
                      duration: const Duration(milliseconds: 180),
                      margin: const EdgeInsets.symmetric(horizontal: 3),
                      width: chon ? 18 : 7,
                      height: 7,
                      decoration: BoxDecoration(
                        color: chon
                            ? Colors.white
                            : Colors.white.withValues(alpha: 0.6),
                        borderRadius: BorderRadius.circular(4),
                        boxShadow: const [
                          BoxShadow(
                            color: Colors.black26,
                            blurRadius: 2,
                          ),
                        ],
                      ),
                    );
                  }),
                ),
              ),
          ],
        ),
      ),
    );
  }
}
