package com.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.Result;
import com.library.entity.Book;
import com.library.mapper.BookMapper;
import com.library.constants.BookCategories;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookMapper bookMapper;

    // 获取所有图书分类
    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        return Result.success(Arrays.asList(BookCategories.ALL_CATEGORIES));
    }

    // 分页查询图书 (用户/管理员)
    @GetMapping
    public Result<IPage<Book>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String category) {
        Page<Book> pageParam = new Page<>(page, size);
        QueryWrapper<Book> query = new QueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            query.and(w -> w.like("title", keyword).or().like("author", keyword));
        }
        if (StringUtils.hasText(category)) {
            query.eq("category", category);
        }
        query.orderByDesc("create_time");
        
        return Result.success(bookMapper.selectPage(pageParam, query));
    }

    // 新增图书 (管理员)
    @PostMapping
    public Result<String> add(@RequestBody Book book) {
        bookMapper.insert(book);
        return Result.success("添加成功");
    }

    // 编辑图书 (管理员)
    @PutMapping
    public Result<String> update(@RequestBody Book book) {
        bookMapper.updateById(book);
        return Result.success("修改成功");
    }

    // 删除图书 (管理员)
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        bookMapper.deleteById(id);
        return Result.success("删除成功");
    }

    // 批量删除图书 (管理员)
    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody Map<String, List<Long>> request) {
        List<Long> ids = request.get("ids");
        if (ids != null && !ids.isEmpty()) {
            bookMapper.deleteBatchIds(ids);
        }
        return Result.success("批量删除成功");
    }

    // 获取单个图书详情
    @GetMapping("/{id}")
    public Result<Book> getBookById(@PathVariable Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            return Result.error("图书不存在");
        }
        return Result.success(book);
    }

    // 获取热门排行榜
    @GetMapping("/rankings")
    public Result<IPage<Book>> getRankings(@RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer size) {
        Page<Book> pageParam = new Page<>(page, size);
        QueryWrapper<Book> query = new QueryWrapper<>();
        query.orderByDesc("heat");
        return Result.success(bookMapper.selectPage(pageParam, query));
    }

    // 上传图书图片
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        
        try {
            // 获取文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            
            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + extension;
            
            // 创建上传目录
            String uploadDir = System.getProperty("user.dir") + "/uploads";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 保存文件
            File destFile = new File(uploadDir, fileName);
            file.transferTo(destFile);
            
            // 返回图片路径
            String imagePath = "/uploads/" + fileName;
            return Result.success(imagePath);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
