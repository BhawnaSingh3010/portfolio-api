package com.bhawna.portfolio.auth;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoginAttemptServiceTest {

    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-19T10:00:00Z"));
    private final LoginAttemptService service = new LoginAttemptService(3, Duration.ofMinutes(15), clock);

    @Test
    void locksOutAfterMaxFailuresAndUnlocksWhenTheWindowEnds() {
        for (int i = 0; i < 3; i++) {
            service.checkAllowed("1.2.3.4");
            service.recordFailure("1.2.3.4");
        }
        assertThatThrownBy(() -> service.checkAllowed("1.2.3.4"))
                .isInstanceOf(TooManyAttemptsException.class);
        assertThatCode(() -> service.checkAllowed("5.6.7.8")).doesNotThrowAnyException();

        clock.advance(Duration.ofMinutes(15));
        assertThatCode(() -> service.checkAllowed("1.2.3.4")).doesNotThrowAnyException();
    }

    @Test
    void successfulLoginResetsTheCounter() {
        service.recordFailure("1.2.3.4");
        service.recordFailure("1.2.3.4");
        service.reset("1.2.3.4");
        service.recordFailure("1.2.3.4");
        assertThatCode(() -> service.checkAllowed("1.2.3.4")).doesNotThrowAnyException();
    }

    private static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }
    }
}
