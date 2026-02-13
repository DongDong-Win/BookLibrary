package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowRecordMapper;
import com.library.service.BorrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BorrowServiceImpl extends ServiceImpl<BorrowRecordMapper, BorrowRecord> implements BorrowService {

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookMapper bookMapper;

    @Override
    @Transactional
    public void borrowBook(Long userId, Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null || book.getInventory() <= 0) {
            throw new IllegalArgumentException("库存不足或图书不存在");
        }

        Long count = borrowRecordMapper.selectCount(new QueryWrapper<BorrowRecord>()
                .eq("user_id", userId)
                .eq("book_id", bookId)
                .eq("status", 0));
        if (count > 0) {
            throw new IllegalArgumentException("您已借阅该书且未归还");
        }

        book.setInventory(book.getInventory() - 1);
        bookMapper.updateById(book);

        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowTime(LocalDateTime.now());
        record.setStatus(0);
        borrowRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public void returnBook(Long recordId, Long currentUserId, String role) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        if (record == null || record.getStatus() == 1) {
            throw new IllegalArgumentException("记录不存在或已归还");
        }

        if (!"ROLE_ADMIN".equals(role) && !record.getUserId().equals(currentUserId)) {
            throw new IllegalArgumentException("无权操作");
        }

        record.setStatus(1);
        record.setReturnTime(LocalDateTime.now());
        borrowRecordMapper.updateById(record);

        Book book = bookMapper.selectById(record.getBookId());
        book.setInventory(book.getInventory() + 1);
        bookMapper.updateById(book);
    }

    @Override
    public List<Map<String, Object>> getMyRecords(Long userId) {
        return borrowRecordMapper.selectMyRecords(userId);
    }

    @Override
    public List<Map<String, Object>> getAllRecords(Integer status, String keyword, String startDate, String endDate, Boolean overdue) {
        return borrowRecordMapper.selectAllRecords(status, keyword, startDate, endDate, overdue);
    }
}
