package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.library.entity.Book;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface BookService extends IService<Book> {
    List<String> getCategories();

    IPage<Book> getBooks(Integer page, Integer size, String keyword, String category);

    void addBook(Book book);

    void updateBook(Book book);

    void deleteBook(Long id);

    void batchDeleteBooks(List<Long> ids);

    Book getBookById(Long id);

    IPage<Book> getRankings(Integer page, Integer size);

    String uploadImage(MultipartFile file);
}
