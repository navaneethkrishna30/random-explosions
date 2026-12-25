# Draws the mod's icon: a lit block of TNT.
# Usage: make-icon.ps1 <output.png>
param([Parameter(Mandatory)][string]$Out)
Add-Type -ReferencedAssemblies System.Drawing -TypeDefinition @'
using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;

public static class TntIcon {
    const int N = 1024;
    static readonly string[] Text = { "###.#..#.###", ".#..##.#..#.", ".#..#.##..#.", ".#..#..#..#." };

    static Color Shade(Color c, double f) {
        Color to = f <= 1 ? Color.Black : Color.White;
        double t = f <= 1 ? 1 - f : f - 1;
        return Color.FromArgb((int)(c.R + (to.R - c.R) * t), (int)(c.G + (to.G - c.G) * t), (int)(c.B + (to.B - c.B) * t));
    }
    static void Face(Graphics g, Color c, params PointF[] p) {
        using (var b = new SolidBrush(c)) g.FillPolygon(b, p);
        using (var e = new Pen(c, 1.5f)) g.DrawPolygon(e, p);
    }
    static void Glow(Graphics g, PointF at, float r, Color c, int alpha) {
        using (var p = new GraphicsPath()) {
            p.AddEllipse(at.X - r, at.Y - r, 2 * r, 2 * r);
            using (var b = new PathGradientBrush(p)) {
                b.CenterColor = Color.FromArgb(alpha, c);
                b.SurroundColors = new[] { Color.FromArgb(0, c) };
                g.FillPath(b, p);
            }
        }
    }
    // u goes right and z goes up, both 0 to 15
    static Color Side(int u, int z, Random rnd) {
        if (z >= 5 && z <= 10) {
            int row = 9 - z, col = u - 2;
            bool ink = row >= 0 && row < 4 && col >= 0 && col < 12 && Text[row][col] == '#';
            return ink ? Color.FromArgb(40, 34, 40) : Shade(Color.FromArgb(236, 230, 222), 1 - rnd.NextDouble() * 0.06);
        }
        Color red = u % 4 == 3 ? Color.FromArgb(150, 34, 24) : Color.FromArgb(222, 62, 40);
        return Shade(red, 1 + (rnd.NextDouble() - 0.5) * 0.16);
    }

    public static void Draw(string file) {
        var rnd = new Random(4);
        double unit = 25, ax = unit * Math.Sqrt(3) / 2, ay = unit / 2;
        using (var big = new Bitmap(N, N, PixelFormat.Format32bppArgb))
        using (var g = Graphics.FromImage(big)) {
            g.SmoothingMode = SmoothingMode.AntiAlias;
            g.PixelOffsetMode = PixelOffsetMode.HighQuality;
            using (var clip = new GraphicsPath()) {
                float d = 400;
                clip.AddArc(0, 0, d, d, 180, 90); clip.AddArc(N - d, 0, d, d, 270, 90);
                clip.AddArc(N - d, N - d, d, d, 0, 90); clip.AddArc(0, N - d, d, d, 90, 90);
                clip.CloseFigure();
                using (var b = new LinearGradientBrush(new Rectangle(0, 0, N, N), Color.FromArgb(70, 40, 58), Color.FromArgb(20, 12, 24), 90f)) g.FillPath(b, clip);
                g.SetClip(clip);
            }
            Func<double, double, double, PointF> P = (x, y, z) => new PointF((float)(512 + (x - y) * ax), (float)(560 + (x + y - 16) * ay - (z - 8) * unit));
            Glow(g, P(8, 8, 20), 560, Color.FromArgb(255, 130, 40), 150);
            for (int a = 0; a < 16; a++) for (int b = 0; b < 16; b++) {
                bool stick = a % 4 != 3 && b % 4 != 3;
                Color top = Shade(stick ? Color.FromArgb(232, 78, 52) : Color.FromArgb(160, 40, 28), 1 + (rnd.NextDouble() - 0.5) * 0.14);
                Face(g, top, P(a, b, 16), P(a + 1, b, 16), P(a + 1, b + 1, 16), P(a, b + 1, 16));
                Face(g, Shade(Side(a, b, rnd), 0.86), P(a, 16, b + 1), P(a + 1, 16, b + 1), P(a + 1, 16, b), P(a, 16, b));
                Face(g, Shade(Side(15 - a, b, rnd), 0.62), P(16, a, b + 1), P(16, a + 1, b + 1), P(16, a + 1, b), P(16, a, b));
            }
            for (int z = 0; z < 5; z++) {
                Color c = z < 4 ? Color.FromArgb(206, 196, 178) : Color.FromArgb(255, 226, 110);
                double x = 7.3 + (z > 2 ? 0.6 : 0), s = 1.5, h = 16 + z * 1.3;
                if (z == 4) Glow(g, P(8.6, 8, h + 0.8), 190, Color.FromArgb(255, 190, 70), 235);
                Face(g, c, P(x, 7.3, h + 1.3), P(x + s, 7.3, h + 1.3), P(x + s, 7.3 + s, h + 1.3), P(x, 7.3 + s, h + 1.3));
                Face(g, Shade(c, z < 4 ? 0.78 : 1.2), P(x, 7.3 + s, h + 1.3), P(x + s, 7.3 + s, h + 1.3), P(x + s, 7.3 + s, h), P(x, 7.3 + s, h));
                Face(g, Shade(c, z < 4 ? 0.58 : 1), P(x + s, 7.3, h + 1.3), P(x + s, 7.3 + s, h + 1.3), P(x + s, 7.3 + s, h), P(x + s, 7.3, h));
            }
            using (var small = new Bitmap(512, 512, PixelFormat.Format32bppArgb))
            using (var s = Graphics.FromImage(small)) {
                s.InterpolationMode = InterpolationMode.HighQualityBicubic; s.PixelOffsetMode = PixelOffsetMode.HighQuality;
                s.DrawImage(big, new Rectangle(0, 0, 512, 512));
                small.Save(file, ImageFormat.Png);
            }
        }
    }
}
'@
[TntIcon]::Draw($Out)
