package com.library.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.Result;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    // 借阅图书
    @PostMapping("/{bookId}")
    @Transactional
    public Result<String> borrowBook(@PathVariable Long bookId) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        
        // Check inventory
        Book book = bookMapper.selectById(bookId);
        if (book == null || book.getInventory() <= 0) {
            return Result.error("库存不足或图书不存在");
        }

        // Check if user has unreturned copy of same book (optional rule, but good for logic)
        Long count = borrowRecordMapper.selectCount(new QueryWrapper<BorrowRecord>()
                .eq("user_id", userId)
                .eq("book_id", bookId)
                .eq("status", 0)); // 0 = unreturned
        if (count > 0) {
            return Result.error("您已借阅该书且未归还");
        }

        // Deduct inventory
        book.setInventory(book.getInventory() - 1);
        bookMapper.updateById(book);

        // Create record
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowTime(LocalDateTime.now());
        record.setStatus(0);
        borrowRecordMapper.insert(record);

        return Result.success("借阅成功");
    }

    // 归还图书 (用户/管理员均可调，管理员强制归还也是这个逻辑)
    @PostMapping("/return/{recordId}")
    @Transactional
    public Result<String> returnBook(@PathVariable Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null || record.getStatus() == 1) {
            return Result.error("记录不存在或已归还");
        }
        
        Long currentUserId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        String role = SecurityContextHolder.getContext().getAuthentication().getAuthorities().iterator().next().getAuthority();
        
        // If not admin, verify ownership
        if (!"ROLE_ADMIN".equals(role) && !record.getUserId().equals(currentUserId)) {
            return Result.error("无权操作");
        }

        // Update record
        record.setStatus(1);
        record.setReturnTime(LocalDateTime.now());
        borrowRecordMapper.updateById(record);

        // Restore inventory
        Book book = bookMapper.selectById(record.getBookId());
        book.setInventory(book.getInventory() + 1);
        bookMapper.updateById(book);

        return Result.success("归还成功");
    }

    // 我的借阅记录
    @GetMapping("/my")
    public Result<List<Map<String, Object>>> myRecords() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        return Result.success(borrowRecordMapper.selectMyRecords(userId));
    }

    // 所有借阅记录 (管理员)
    @GetMapping("/all")
    public Result<List<Map<String, Object>>> allRecords(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Boolean overdue) {
        return Result.success(borrowRecordMapper.selectAllRecords(status, keyword, startDate, endDate, overdue));
    }
}
