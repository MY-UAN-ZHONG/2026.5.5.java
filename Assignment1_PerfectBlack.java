import java.awt.Color;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedList;
import java.util.Queue;
import javax.imageio.ImageIO;

public class Assignment1_PerfectBlack {

    // 【修正1】極度嚴格的紅色判斷：只抓純紅標記線，絕對放過老虎的橘色毛皮！
    private static boolean isRedMarker(int rgb) {
        Color c = new Color(rgb);
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();
        // 真正的紅線：紅色值極高(>180)，且幾乎不含綠色或藍色(<80)
        // 老虎的橘色毛皮即使很紅，但綠色通常大於100，所以會被安全排除
        return r > 180 && g < 80 && b < 80;
    }

    public static void main(String[] args) {
        try {
            System.out.println("=== Assignment 1: Ultimate Flood Fill Segmentation ===");
            String inputFileName = "tiger.jpg";
            String outputFileName = "perfect_black_tiger.jpg";
            System.out.println("正在處理圖片：" + inputFileName + " ...");

            File inputFile = new File(inputFileName);
            BufferedImage img = ImageIO.read(inputFile);
            int width = img.getWidth();
            int height = img.getHeight();

            boolean[][] isBackground = new boolean[width][height];
            Queue<Point> queue = new LinkedList<>();

            // 【修正2】倒墨水策略：從上方天空、以及左右下角的雪地同時灌入黑色！
            // 1. 頂部邊緣全下 (天空絕對是背景)
            for (int x = 0; x < width; x++) {
                if (!isRedMarker(img.getRGB(x, 0))) {
                    isBackground[x][0] = true; 
                    queue.add(new Point(x, 0));
                }
            }
            // 2. 左下角雪地滴入墨水
            if (!isRedMarker(img.getRGB(0, height - 1))) {
                isBackground[0][height - 1] = true; 
                queue.add(new Point(0, height - 1));
            }
            // 3. 右下角雪地滴入墨水
            if (!isRedMarker(img.getRGB(width - 1, height - 1))) {
                isBackground[width - 1][height - 1] = true; 
                queue.add(new Point(width - 1, height - 1));
            }

            // BFS 漫水填充 (Flood Fill)
            int[] dx = {-1, 1, 0, 0};
            int[] dy = {0, 0, -1, 1};

            while (!queue.isEmpty()) {
                Point p = queue.poll();
                
                // 往上下左右四個方向蔓延
                for (int i = 0; i < 4; i++) {
                    int nx = p.x + dx[i];
                    int ny = p.y + dy[i];
                    
                    if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                        // 如果該點還沒走過，且「不是紅線」，就讓墨水蔓延
                        if (!isBackground[nx][ny] && !isRedMarker(img.getRGB(nx, ny))) {
                            isBackground[nx][ny] = true; 
                            queue.add(new Point(nx, ny)); 
                        }
                    }
                }
            }

            // 根據蔓延結果重新繪製圖片
            BufferedImage resultImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    // 如果是被墨水淹沒的背景，或者是紅線本身 -> 塗成純黑
                    if (isBackground[x][y] || isRedMarker(img.getRGB(x, y))) {
                        resultImg.setRGB(x, y, Color.BLACK.getRGB());
                    } 
                    // 在紅線保護圈內的區域 -> 100% 保留原本的高清彩色圖案！
                    else {
                        resultImg.setRGB(x, y, img.getRGB(x, y));
                    }
                }
            }

            // 儲存結果
            ImageIO.write(resultImg, "jpg", new File(outputFileName));
            System.out.println("影像處理完成！完美去背結果已儲存為: " + outputFileName);

        } catch (Exception e) {
            System.out.println("發生錯誤！請確認「tiger.jpg」是否跟程式放在同一個資料夾。");
            e.printStackTrace();
        }
    }
}