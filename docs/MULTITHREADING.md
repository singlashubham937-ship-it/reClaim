# Multithreading in reClaim

## Producer-Consumer Implementation

The project uses multithreading in NotificationService.

### Producer
The sendNotification() method creates notifications and adds them to a shared queue.

### Consumer
The consumeNotifications() method runs on a separate thread and processes pending notifications by saving them through NotificationRepository.

### Thread Concepts Used

1. Thread creation using the Thread class.
2. start() to execute the consumer thread.
3. setDaemon(true) to configure the background thread.
4. synchronized methods and blocks to protect shared data.
5. wait() to pause a producer when the queue is full.
6. wait() to pause the consumer when the queue is empty.
7. notifyAll() to wake waiting threads.
8. interrupt() to handle interruption.
9. join(3000) to wait for consumer termination.

### Bounded Queue

The notification queue has a maximum capacity of 100.

This prevents unlimited notifications from accumulating in memory.

### Shutdown

The close() method marks the service as closed, wakes waiting threads, and waits up to three seconds for the consumer thread to finish.

## Thread Synchronization and Queue Management

The notification service uses synchronized methods and blocks to prevent multiple threads from modifying shared data simultaneously.

- The producer waits when the queue reaches its capacity.
- The consumer waits when the queue is empty.
- notifyAll() wakes waiting threads when queue conditions change.
- The consumer processes database operations outside the synchronized block to reduce lock holding time.

This approach helps prevent race conditions while maintaining producer-consumer coordination.
