package com.example.meeting.common.distributedlock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class DistributedLockService {

    private final RedissonClient redissonClient;
    private static final String LOCK_PREFIX = "lock:";

    /**
     * 락 실행 (자동 해제) - 타임아웃 설정
     */
    public <T> T executeWithLock(String key, Duration timeout, Duration waitTimeout, LockCallback<T> callback) {
        String lockKey = LOCK_PREFIX + key;
        RLock lock = redissonClient.getLock(lockKey);
        
        try {
            boolean acquired = lock.tryLock(waitTimeout.toMillis(), timeout.toMillis(), TimeUnit.MILLISECONDS);
            if (!acquired) {
                throw new RuntimeException("락 획득 실패: " + key);
            }
            
            return callback.execute();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("락 획득 중 인터럽트 발생: " + key, e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 락 콜백 인터페이스
     */
    @FunctionalInterface
    public interface LockCallback<T> {
        T execute();
    }
} 