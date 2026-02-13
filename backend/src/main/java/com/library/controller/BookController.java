package com.library.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.common.Result;
import com.library.entity.Book;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    // 获取所有图书分类
    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        return Result.success(bookService.getCategories());
    }

    @GetMapping
    public Result<IPage<Book>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String category) {
        return Result.success(bookService.getBooks(page, size, keyword, category));
    }

    @PostMapping
    public Result<String> add(@RequestBody Book book) {
        bookService.addBook(book);
        return Result.success("添加成功");
    }

    @PutMapping
    public Result<String> update(@RequestBody Book book) {
        bookService.updateBook(book);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success("删除成功");
    }

    @DeleteMapping("/batch")
    public Result<String> batchDelete(@RequestBody Map<String, List<Long>> request) {
        List<Long> ids = request.get("ids");
        bookService.batchDeleteBooks(ids);
        return Result.success("批量删除成功");
    }

    @GetMapping("/{id}")
    public Result<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        if (book == null) {
            return Result.error("图书不存在");
        }
        return Result.success(book);
    }

    @GetMapping("/rankings")
    public Result<IPage<Book>> getRankings(@RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(bookService.getRankings(page, size));
    }

    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        String imagePath = bookService.uploadImage(file);
        return Result.success(imagePath);
    }
}
