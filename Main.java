import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.AsynchronousFileChannel;
import java.nio.file.*;
import java.util.concurrent.Future;

public class Main {
    public static void main(String[] args) {
        Path source1 = Paths.get("file1.txt");
        Path source2 = Paths.get("file2.txt");
        Path syncCopy = Paths.get("copy_sync.txt");
        Path asyncCopy = Paths.get("copy_async.txt");

        // синхронное копирование
        try {
            if (Files.exists(source1)) {
                Files.copy(source1, syncCopy, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Файл скопирован (синхронно): " + syncCopy.toAbsolutePath());
            } else {
                System.out.println("Исходный файл не найден");
                return;
            }
        } catch (IOException e) {
            System.out.println("Ошибка при синхронном копировании: " + e.getMessage());
        }

        // асинхронное копирвоание
        try (AsynchronousFileChannel inChannel = AsynchronousFileChannel.open(source2, StandardOpenOption.READ);
             AsynchronousFileChannel outChannel = AsynchronousFileChannel.open(asyncCopy, StandardOpenOption.WRITE, StandardOpenOption.CREATE)) {

            ByteBuffer buffer = ByteBuffer.allocate(1024);
            long position = 0;

            Future<Integer> readOp = inChannel.read(buffer, position);
            while (!readOp.isDone()) {
                System.out.println("Чтение из файла...");
            }

            buffer.flip();

            Future<Integer> writeOp = outChannel.write(buffer, position);
            while (!writeOp.isDone()) {
                System.out.println("Запись в файл...");
            }

            System.out.println("Файл успешно скопирован (асинхронно): " + asyncCopy.toAbsolutePath());

        } catch (IOException e) {
            System.out.println("Ошибка при асинхронном копировании: " + e.getMessage());
        }
    }
}
