Add-Type -AssemblyName System.Drawing
$img=[Drawing.Bitmap]::new(832,664)
$g=[Drawing.Graphics]::FromImage($img)
$g.Clear([Drawing.ColorTranslator]::FromHtml('#142328'))
$g.InterpolationMode='NearestNeighbor'
$g.PixelOffsetMode='Half'
$g.TextRenderingHint='AntiAliasGridFit'
function Label($s,$x,$y,$sz,$color,$center=$false){
$f=[Drawing.Font]::new('Segoe UI',$sz,[Drawing.FontStyle]::Bold,[Drawing.GraphicsUnit]::Pixel)
$b=[Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml($color))
if($center){$x-=$g.MeasureString($s,$f).Width/2}
$g.DrawString($s,$f,$b,$x,$y);$b.Dispose();$f.Dispose()
}
foreach($n in 0,1){
$base=24+322*$n
$nm=@('crypt','castle')[$n]
$t=@('СКЛЕП    /    БЫСТРЫЙ ЗОМБИ','ЗАМОК    /    МАГ')[$n]
Label $t 30 $base 18 '#F7EBCD'
Label (@('Рывок   ·   подготовка 0,36 с','Выстрел   ·   подготовка 0,64 с')[$n]) 540 $base 15 '#94DCC8'
$ls=@('Стойка','Подготовка 1','Подготовка 2','Подготовка 3','Рывок 1','Рывок 2')
if($n){$ls[4]='ВЫПУСК';$ls[5]='Возврат'}
foreach($i in 0..5){
$c=if($i -eq 4){'#FFD174'}else{'#D3E5E0'}
Label $ls[$i] (96+128*$i) ($base+36) 14 $c $true}
$im=[Drawing.Bitmap]::new(384,112)
$lock=$im.LockBits([Drawing.Rectangle]::new(0,0,384,112),'WriteOnly','Format32bppArgb')
[Runtime.InteropServices.Marshal]::Copy([IO.File]::ReadAllBytes("$pwd/$nm.raw"),0,$lock.Scan0,(384*112*4))
$im.UnlockBits($lock)
$g.DrawImage($im,32,($base+62),768,224)
$g.DrawRectangle([Drawing.Pen]::new([Drawing.Color]::FromArgb(255,209,116),3),545,($base+62),126,224)
$im.Dispose()
}
$g.Dispose();$img.Save("$pwd/Ruinbound-poses-2x.png",[Drawing.Imaging.ImageFormat]::Png);$img.Dispose()
