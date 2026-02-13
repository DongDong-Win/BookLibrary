package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.constants.BookCategories;
import com.library.entity.Book;
import com.library.mapper.BookMapper;
import com.library.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    private final BookMapper bookMapper;

    @Override
    public List<String> getCategories() {
        return Arrays.asList(BookCategories.ALL_CATEGORIES);
    }

    @Override
    public IPage<Book> getBooks(Integer page, Integer size, String keyword, String category) {
        Page<Book> pageParam = new Page<>(page, size);
        QueryWrapper<Book> query = new QueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            query.and(w -> w.like("title", keyword).or().like("author", keyword));
        }
        if (StringUtils.hasText(category)) {
            query.eq("category", category);
        }
        query.orderByDesc("create_time");

        return bookMapper.selectPage(pageParam, query);
    }

    @Override
    public void addBook(Book book) {
        bookMapper.insert(book);
    }

    @Override
    public void updateBook(Book book) {
        bookMapper.updateById(book);
    }

    @Override
    public void deleteBook(Long id) {
        bookMapper.deleteById(id);
    }

    @Override
    public void batchDeleteBooks(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            bookMapper.deleteBatchIds(ids);
        }
    }

    @Override
    public Book getBookById(Long id) {
        return bookMapper.selectById(id);
    }

    @Override
    public IPage<Book> getRankings(Integer page, Integer size) {
        Page<Book> pageParam = new Page<>(page, size);
        QueryWrapper<Book> query = new QueryWrapper<>();
        query.orderByDesc("heat");
        return bookMapper.selectPage(pageParam, query);
    }

    @Override
    public String uploadImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文件");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));

            String fileName = UUID.randomUUID().toString() + extension;

            String uploadDir = System.getProperty("user.dir") + "/uploads";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File destFile = new File(uploadDir, fileName);
            file.transferTo(destFile);

            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new RuntimeException("上传失败: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("上传失败: " + e.getMessage());
        }
    }
}
