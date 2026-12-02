/***********************************
 * @author: YuZhangWang
 * @date: 2021-10-08 04:26:00
 * @link: https://yuzhang.wang/
 ***********************************/

package wang.yuzhang;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;

public class RunCopy
{
    public static void main(String[] Arguments)
    {
        if (Arguments.length != 2)
        {
            System.out.println("用法：java wang.yuzhang.RunCopy <源目录> <目标目录>");
            return;
        }

        try
        {
            CopyDirectory(Paths.get(Arguments[0]), Paths.get(Arguments[1]));
            System.out.println("目录复制完成。");
        }
        catch (IOException | IllegalArgumentException ErrorObject)
        {
            System.err.println("复制失败：" + ErrorObject.getMessage());
        }
    }

    public static void CopyDirectory(Path SourceDirectory, Path DestinationDirectory) throws IOException
    {
        Path SourceRoot = SourceDirectory.toAbsolutePath().normalize();
        Path DestinationRoot = DestinationDirectory.toAbsolutePath().normalize();
        if (!Files.isDirectory(SourceRoot))
        {
            throw new IllegalArgumentException("源路径不存在或不是目录：" + SourceRoot);
        }
        if (SourceRoot.equals(DestinationRoot) || DestinationRoot.startsWith(SourceRoot))
        {
            throw new IllegalArgumentException("目标目录不能位于源目录内部");
        }

        Files.createDirectories(DestinationRoot);
        Files.walkFileTree(SourceRoot, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult preVisitDirectory(Path DirectoryPath, BasicFileAttributes Attributes)
                throws IOException
            {
                Path RelativePath = SourceRoot.relativize(DirectoryPath);
                Files.createDirectories(DestinationRoot.resolve(RelativePath));
                return FileVisitResult.CONTINUE;
            }

            @Override public FileVisitResult visitFile(Path FilePath, BasicFileAttributes Attributes) throws IOException
            {
                Path RelativePath = SourceRoot.relativize(FilePath);
                Files.copy(FilePath, DestinationRoot.resolve(RelativePath), StandardCopyOption.REPLACE_EXISTING);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
