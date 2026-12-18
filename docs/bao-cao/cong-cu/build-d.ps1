param(
    [string]$Md,
    [string]$Docx,
    [string]$Pdf,
    [double]$FontSize  = 13,
    [double]$TableFont = 10,
    [double]$TopCm     = 2.5,
    [double]$BottomCm  = 2.5,
    [double]$LeftCm    = 3.0,
    [double]$RightCm   = 2.0,
    [double]$LineSpacing = 1.5,
    [int]$TocDepth     = 2
)
$ErrorActionPreference = 'Stop'

# Mac dinh lay theo vi tri script, khong phu thuoc o dia hay thu muc dang dung.
$reportDir = Split-Path -Parent $PSScriptRoot
if (-not $Md)   { $Md   = Join-Path $reportDir 'BAO_CAO_CHINH.md' }
if (-not $Docx) { $Docx = Join-Path $reportDir 'BaoCao-INT4211-Nhom555.docx' }
if (-not $Pdf)  { $Pdf  = Join-Path $reportDir 'BaoCao-INT4211-Nhom555.pdf' }
$Md   = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Md)
$Docx = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Docx)
$Pdf  = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($Pdf)
$dir    = Split-Path $Docx -Parent
$pandoc = "$env:LOCALAPPDATA\Pandoc\pandoc.exe"
$cm     = 28.3464567

foreach ($f in @($Docx, $Pdf)) {
  if (-not (Test-Path $f)) { continue }
  $xoa = $false
  for ($i = 0; $i -lt 15; $i++) {
    try { Remove-Item $f -Force -ErrorAction Stop; $xoa = $true; break }
    catch { Start-Sleep -Seconds 2 }
  }
  if (-not $xoa) { throw "Khong xoa duoc $f (dang bi khoa)" }
}

# ---- Pandoc bo raw HTML <br> trong o bang, nen doi sang sentinel roi thay bang
#      ngat dong mem trong Word (^l) de giu xuong dong trong o.
$mdTam = Join-Path $dir '_build_tmp.md'
$noiDung = [System.IO.File]::ReadAllText($Md, [System.Text.Encoding]::UTF8)
$noiDung = [regex]::Replace($noiDung, '<br\s*/?>', '@@BR@@')
[System.IO.File]::WriteAllText($mdTam, $noiDung, (New-Object System.Text.UTF8Encoding($false)))

try {
  & $pandoc $mdTam -o $Docx --toc --toc-depth=$TocDepth --resource-path=$dir `
    --metadata title="BÁO CÁO ĐỒ ÁN CUỐI KỲ" `
    --metadata subtitle="Hệ thống quản lý nhà trọ – phòng cho thuê 555Rental" `
    --metadata author="Nhóm 555 – INT4211 – Đề 12" `
    --metadata date="Tháng 12 năm 2026"
  if ($LASTEXITCODE -ne 0) { throw "pandoc loi" }
} finally {
  Remove-Item $mdTam -Force -ErrorAction SilentlyContinue
}

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
try {
  $doc = $word.Documents.Open($Docx, $false, $false, $false)

  # ---- Doi sentinel @@BR@@ thanh ngat dong mem (^l) trong o bang
  try {
    $f = $doc.Content.Find
    $f.ClearFormatting(); $f.Replacement.ClearFormatting()
    $f.Forward = $true; $f.Wrap = 1; $f.MatchCase = $true; $f.MatchWildcards = $false
    $null = $f.Execute("@@BR@@", $true, $false, $false, $false, $false, $true, 1, $false, "^l", 2)
  } catch { Write-Host "Khong thay duoc @@BR@@: $($_.Exception.Message)" }

  # ---- Trang A4, le chuan do an: trai 3 - phai 2 - tren/duoi 2,5 cm
  $ps = $doc.PageSetup
  $ps.PageWidth = 595.3; $ps.PageHeight = 841.9
  $ps.TopMargin    = $TopCm * $cm
  $ps.BottomMargin = $BottomCm * $cm
  $ps.LeftMargin   = $LeftCm * $cm
  $ps.RightMargin  = $RightCm * $cm

  # ---- Than bai: Times New Roman 13, gian dong 1,5, can deu hai ben
  $linePts = $LineSpacing * 12
  foreach ($ten in @("Normal", "Body Text", "First Paragraph", "Compact", "Block Text")) {
    try {
      $s = $doc.Styles.Item($ten)
      $s.Font.Name = "Times New Roman"
      $s.Font.Size = $FontSize
      $s.ParagraphFormat.Alignment = 3
      $s.ParagraphFormat.SpaceBefore = 0
      $s.ParagraphFormat.SpaceAfter = 4
      $s.ParagraphFormat.LineSpacingRule = 5
      $s.ParagraphFormat.LineSpacing = $linePts
    } catch { }
  }

  $h1 = $doc.Styles.Item("Heading 1")
  $h1.Font.Name = "Times New Roman"; $h1.Font.Size = 16; $h1.Font.Bold = $true
  $h1.Font.Italic = $false; $h1.Font.Color = 7239183
  $h1.ParagraphFormat.Alignment = 0
  $h1.ParagraphFormat.SpaceBefore = 12; $h1.ParagraphFormat.SpaceAfter = 8
  $h1.ParagraphFormat.LineSpacingRule = 0
  $h1.ParagraphFormat.KeepWithNext = $true

  $h2 = $doc.Styles.Item("Heading 2")
  $h2.Font.Name = "Times New Roman"; $h2.Font.Size = 14; $h2.Font.Bold = $true
  $h2.Font.Italic = $false; $h2.Font.Color = 4869899
  $h2.ParagraphFormat.Alignment = 0
  $h2.ParagraphFormat.SpaceBefore = 10; $h2.ParagraphFormat.SpaceAfter = 5
  $h2.ParagraphFormat.LineSpacingRule = 0
  $h2.ParagraphFormat.KeepWithNext = $true

  $h3 = $doc.Styles.Item("Heading 3")
  $h3.Font.Name = "Times New Roman"; $h3.Font.Size = $FontSize; $h3.Font.Bold = $true
  $h3.Font.Italic = $true; $h3.Font.Color = 0
  $h3.ParagraphFormat.Alignment = 0
  $h3.ParagraphFormat.SpaceBefore = 8; $h3.ParagraphFormat.SpaceAfter = 4
  $h3.ParagraphFormat.LineSpacingRule = 0
  $h3.ParagraphFormat.KeepWithNext = $true

  foreach ($ten in @("Title", "Subtitle", "Author", "Date", "Table", "TOC 1", "TOC 2")) {
    try { $doc.Styles.Item($ten).Font.Name = "Times New Roman" } catch { }
  }
  try { $doc.Styles.Item("Title").Font.Size = 20; $doc.Styles.Item("Title").Font.Bold = $true } catch { }
  try { $doc.Styles.Item("Subtitle").Font.Size = 14; $doc.Styles.Item("Subtitle").Font.Italic = $true } catch { }
  try { $doc.Styles.Item("Author").Font.Size = $FontSize } catch { }
  try { $doc.Styles.Item("Date").Font.Size = $FontSize } catch { }
  try { $doc.Styles.Item("Table").Font.Size = $TableFont } catch { }
  try {
    $doc.Styles.Item("TOC 1").Font.Size = 12
    $doc.Styles.Item("TOC 1").ParagraphFormat.LineSpacingRule = 0
    $doc.Styles.Item("TOC 1").ParagraphFormat.SpaceBefore = 3
    $doc.Styles.Item("TOC 1").ParagraphFormat.SpaceAfter = 0
    $doc.Styles.Item("TOC 2").Font.Size = 12
    $doc.Styles.Item("TOC 2").ParagraphFormat.LineSpacingRule = 0
    $doc.Styles.Item("TOC 2").ParagraphFormat.SpaceBefore = 0
    $doc.Styles.Item("TOC 2").ParagraphFormat.SpaceAfter = 0
  } catch { }

  # ---- Doi tieu de muc luc sang tieng Viet
  $tocH = @()
  foreach ($p in $doc.Paragraphs) {
    if ($p.Style.NameLocal -eq "TOC Heading") { $tocH += $p }
  }
  foreach ($p in $tocH) {
    $p.Range.Text = "MỤC LỤC"
    $p.Range.Font.Name = "Times New Roman"
    $p.Range.Font.Size = 16
    $p.Range.Font.Bold = $true
    $p.Range.ParagraphFormat.Alignment = 1
    $p.Range.ParagraphFormat.SpaceAfter = 12
    $p.Range.ParagraphFormat.LineSpacingRule = 0
  }

  # ---- Bang: 11 pt, gian dong don, day du vien
  $textW = $ps.PageWidth - $ps.LeftMargin - $ps.RightMargin
  foreach ($t in $doc.Tables) {
    try {
      $t.Range.Font.Size = $TableFont
      $t.Range.ParagraphFormat.SpaceBefore = 0
      $t.Range.ParagraphFormat.SpaceAfter = 0
      $t.Range.ParagraphFormat.LineSpacingRule = 0
      $t.TopPadding = 1.5; $t.BottomPadding = 1.5
      $t.LeftPadding = 2.5; $t.RightPadding = 2.5
      $t.Rows.Item(1).HeadingFormat = $true
      $t.Range.ParagraphFormat.Alignment = 0
      $t.Borders.Enable = $true
      foreach ($idx in @(-1, -2, -3, -4, -5, -6)) {
        try { $b = $t.Borders.Item($idx); $b.LineStyle = 1; $b.LineWidth = 4 } catch { }
      }
      foreach ($idx in @(-7, -8)) { try { $t.Borders.Item($idx).LineStyle = 0 } catch { } }
      try { $t.Rows.Item(1).Shading.BackgroundPatternColor = 15921906 } catch { }

      # Chia cot: hard = vua du tu dai nhat (khong ngat tu), soft = thoai mai
      $cols = $t.Columns.Count
      $score = @(); $hard = @(); $soft = @()
      for ($c = 1; $c -le $cols; $c++) {
        $tong = 0; $dem = 0; $max = 0; $unit = 0
        foreach ($cell in $t.Columns.Item($c).Cells) {
          $txt = $cell.Range.Text.Trim()
          $len = $txt.Length
          $tong += $len; $dem++
          if ($len -gt $max) { $max = $len }
          foreach ($w in ($txt -split '\s+')) { if ($w.Length -gt $unit) { $unit = $w.Length } }
        }
        $avg = if ($dem -gt 0) { $tong / $dem } else { 6 }
        if ($max -gt 45) { $max = 45 }
        $s = 0.6 * $avg + 0.4 * $max
        if ($s -lt 6) { $s = 6 }
        $score += $s
        $h = $unit * 5.4 + 8
        $m12 = $max
        if ($m12 -gt 12) { $m12 = 12 }
        $h2 = $m12 * 4.2
        if ($h2 -gt $h) { $h = $h2 }
        if ($h -lt 26) { $h = 26 }
        if ($h -gt 165) { $h = 165 }
        $m = $max
        if ($m -gt 34) { $m = 34 }
        $sf = $m * 3.5
        if ($sf -lt $h + 16) { $sf = $h + 16 }
        $hard += $h
        $soft += $sf
      }
      $tongScore = ($score | Measure-Object -Sum).Sum
      $tongHard = ($hard | Measure-Object -Sum).Sum
      $tongSoft = ($soft | Measure-Object -Sum).Sum
      if ($tongScore -gt 0 -and $tongHard -gt 0) {
        $rong = @()
        if ($tongSoft -le $textW) {
          $extra = $textW - $tongSoft
          for ($c = 0; $c -lt $cols; $c++) { $rong += $soft[$c] + $extra * $score[$c] / $tongScore }
        } elseif ($tongHard -ge $textW) {
          for ($c = 0; $c -lt $cols; $c++) { $rong += $hard[$c] * $textW / $tongHard }
        } else {
          $con = $textW - $tongHard
          $mem = $tongSoft - $tongHard
          for ($c = 0; $c -lt $cols; $c++) { $rong += $hard[$c] + $con * ($soft[$c] - $hard[$c]) / $mem }
        }
        $t.AllowAutoFit = $false
        $t.PreferredWidthType = 3
        $t.PreferredWidth = $textW
        for ($c = 1; $c -le $cols; $c++) {
          $t.Columns.Item($c).Width = [Math]::Round($rong[$c-1], 1)
        }
      }
      try { $t.Rows.AllowBreakAcrossPages = $false } catch { }
    } catch { }
  }

  # ---- O bang chi chua mot ten dai (ten file, endpoint): chen diem ngat sau '_'
  #      de Word xuong dong tai dau '_' thay vi be doi tu.
  $zw = [char]0x200B
  foreach ($tb in $doc.Tables) {
    foreach ($cell in $tb.Range.Cells) {
      try {
        $sach = $cell.Range.Text.Trim([char]13, [char]7, [char]32)
        $dai = [regex]::Match($sach, '\S{18,}')
        if ($dai.Success -and $dai.Value -match '[_./@-]') {
          $tenCu = $cell.Range.Font.Name
          $coCu = $cell.Range.Font.Size
          $moi = [regex]::Replace($sach, '\S{18,}', {
            param($m)
            if ($m.Value -match '[_./@-]') { return ($m.Value -replace '([_./@-])', ('$1' + $zw)) }
            return $m.Value
          })
          $cell.Range.Text = $moi
          $cell.Range.Font.Name = $tenCu
          $cell.Range.Font.Size = $coCu
        }
      } catch { }
    }
  }

  # ---- Bang ngan (<= 20 dong): giu ca bang tren mot trang
  foreach ($t in $doc.Tables) {
    try {
      $t.Rows.AllowBreakAcrossPages = $false
      if ($t.Rows.Count -le 20) {
        for ($r = 1; $r -lt $t.Rows.Count; $r++) {
          $t.Rows.Item($r).Range.ParagraphFormat.KeepWithNext = $true
        }
      }
    } catch { }
  }

  # ---- Khoi ma: Consolas, can trai, gian dong don
  try {
    $sc = $doc.Styles.Item("Source Code")
    $sc.Font.Name = "Consolas"; $sc.Font.Size = 9.5
    $sc.ParagraphFormat.Alignment = 0
    $sc.ParagraphFormat.LineSpacingRule = 0
    $sc.ParagraphFormat.SpaceBefore = 3
    $sc.ParagraphFormat.SpaceAfter = 3
    $sc.ParagraphFormat.LeftIndent = 4
    $sc.ParagraphFormat.RightIndent = 0
  } catch { }
  try {
    $doc.Styles.Item("Verbatim Char").Font.Name = "Consolas"
    $doc.Styles.Item("Verbatim Char").Font.Size = 10
  } catch { }

  # ---- Ngat trang truoc muc luc va tung chuong
  $so = 0
  foreach ($p in $doc.Paragraphs) {
    $sn = $p.Style.NameLocal
    if ($sn -eq "TOC Heading" -or $sn -eq "Heading 1") { $p.PageBreakBefore = -1; $so++ }
    elseif ($sn -eq "Source Code") {
      $p.Range.Font.Name = "Consolas"; $p.Range.Font.Size = 9.5
      $p.KeepWithNext = $true
      $p.KeepTogether = $true
    }
    try {
      if ($p.Range.InlineShapes.Count -gt 0) { $p.KeepWithNext = $true }
    } catch { }
  }

  # ---- Header / footer
  $sec = $doc.Sections.Item(1)
  $hf = $sec.Headers.Item(1).Range
  $hf.Text = "Báo cáo đồ án INT4211 – Nhóm 555 – 555Rental"
  $hf.ParagraphFormat.Alignment = 1
  $hf.Font.Name = "Times New Roman"; $hf.Font.Size = 11; $hf.Font.Italic = $true
  $ft = $sec.Footers.Item(1).Range
  $ft.Text = "Trang "
  $ft.Collapse(0)
  $null = $ft.Fields.Add($ft, 33)
  $sec.Footers.Item(1).Range.ParagraphFormat.Alignment = 1
  $sec.Footers.Item(1).Range.Font.Name = "Times New Roman"
  $sec.Footers.Item(1).Range.Font.Size = 11

  try { $doc.TablesOfContents.Item(1).Update() } catch { try { $doc.Fields.Update() } catch { } }

  # ---- Bo cac doan trong o cuoi van ban (tranh sinh trang trang)
  $nPara = $doc.Paragraphs.Count
  while ($nPara -gt 2) {
    $pCuoi = $doc.Paragraphs.Item($nPara - 1)
    $chu = ($pCuoi.Range.Text -replace "`r|`a|`f", "").Trim()
    if ($chu.Length -gt 0) { break }
    try { $pCuoi.Range.Delete() | Out-Null } catch { break }
    $nPara--
  }
  $pCuoi = $doc.Paragraphs.Item($doc.Paragraphs.Count)
  if ((($pCuoi.Range.Text -replace "`r|`a|`f", "").Trim()).Length -eq 0) {
    $pCuoi.Range.Font.Size = 1
    $pCuoi.SpaceAfter = 0
    $pCuoi.LineSpacingRule = 0
  }

  $doc.Save()
  $pages = $doc.ComputeStatistics(2)
  $words = $doc.ComputeStatistics(0)
  Write-Host ("Trang: {0} | Tu: {1} | Bang: {2} | Anh: {3} | Ngat trang: {4}" -f $pages, $words, $doc.Tables.Count, $doc.InlineShapes.Count, $so)
  $doc.ExportAsFixedFormat($Pdf, 17)
  $doc.Close($false)
} finally {
  try { $word.Quit() } catch { }
  [void][Runtime.InteropServices.Marshal]::ReleaseComObject($word)
}

# ---- Giu anh goc do phan giai trong DOCX: mot so ban Word (WPS) ha do phan giai
#      media khi Save(), trong khi PDF xuat tu bo nho van giu anh goc. Thay lai
#      cac entry word/media/* bang dung file PNG goc theo thu tu xuat hien trong markdown.
try {
  Add-Type -AssemblyName System.IO.Compression
  Add-Type -AssemblyName System.IO.Compression.FileSystem
  $mdDir = Split-Path $Md -Parent
  $mdText = [System.IO.File]::ReadAllText($Md, [System.Text.Encoding]::UTF8)
  $refs = @()
  foreach ($m in [regex]::Matches($mdText, '!\[[^\]]*\]\(([^)]+)\)')) { $refs += $m.Groups[1].Value }
  $zip = [System.IO.Compression.ZipFile]::Open($Docx, 'Update')
  try {
    $e = $zip.GetEntry('word/document.xml'); $sr = New-Object System.IO.StreamReader($e.Open()); $docXml = $sr.ReadToEnd(); $sr.Close()
    $e = $zip.GetEntry('word/_rels/document.xml.rels'); $sr = New-Object System.IO.StreamReader($e.Open()); $relsXml = $sr.ReadToEnd(); $sr.Close()
    $relMap = @{}
    foreach ($m in [regex]::Matches($relsXml, '<Relationship[^>]*Id="([^"]+)"[^>]*Target="([^"]+)"')) { $relMap[$m.Groups[1].Value] = $m.Groups[2].Value }
    $media = @()
    foreach ($m in [regex]::Matches($docXml, '<a:blip[^>]*r:embed="([^"]+)"')) {
      $t = $relMap[$m.Groups[1].Value]
      if ($t -like 'media/*') { $media += ('word/' + $t) }
    }
    if ($media.Count -eq $refs.Count) {
      for ($i = 0; $i -lt $refs.Count; $i++) {
        $src = Join-Path $mdDir $refs[$i]
        if (-not (Test-Path -LiteralPath $src)) { continue }
        $entry = $zip.GetEntry($media[$i])
        if (-not $entry) { continue }
        $bytes = [System.IO.File]::ReadAllBytes($src)
        $st = $entry.Open(); $st.SetLength(0); $st.Write($bytes, 0, $bytes.Length); $st.Close()
      }
    } else {
      Write-Host ("Bo qua giu anh goc DOCX: media {0} != markdown {1}" -f $media.Count, $refs.Count) -ForegroundColor Yellow
    }
  } finally { $zip.Dispose() }
} catch { Write-Host ("Khong giu duoc anh goc trong DOCX: " + $_.Exception.Message) -ForegroundColor Yellow }

Get-Item $Docx, $Pdf | Select-Object Name, @{n='KB';e={[int]($_.Length/1KB)}} | Format-Table -AutoSize
