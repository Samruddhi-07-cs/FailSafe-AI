package com.failsafeai.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.failsafeai.dto.FailureChainResponse;
import com.failsafeai.entity.ApplicationEntity;
import com.failsafeai.entity.ApplicationType;
import com.failsafeai.entity.TaskDependencyEntity;
import com.failsafeai.entity.TaskEntity;
import com.failsafeai.entity.TaskStatus;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.entity.UserRole;

class FailureChainAnalyzerTests {

    @Test
    void bfsAndCriticalPathExposeDownstreamTasks() {
        UserEntity owner = new UserEntity("Demo", "demo@example.com", "hash", UserRole.STUDENT);
        ApplicationEntity application = new ApplicationEntity(owner, ApplicationType.SCHOLARSHIP,
                "Demo", LocalDate.now().plusDays(5));
        TaskEntity first = new TaskEntity(application, "Submit income", null, null);
        first.updateStatus(TaskStatus.PENDING);
        TaskEntity middle = new TaskEntity(application, "Resolve verification", null, null);
        TaskEntity last = new TaskEntity(application, "Submit application", null, null);
        ReflectionTestUtils.setField(first, "id", 1L);
        ReflectionTestUtils.setField(middle, "id", 2L);
        ReflectionTestUtils.setField(last, "id", 3L);

        TaskDependencyEntity firstToMiddle = new TaskDependencyEntity(first, middle);
        TaskDependencyEntity middleToLast = new TaskDependencyEntity(middle, last);

        FailureChainResponse result = new FailureChainAnalyzer().analyze(List.of(first, middle, last),
                List.of(firstToMiddle, middleToLast));

        assertEquals(3, result.blockedTaskCount());
        assertTrue(result.blockedTasks().get(0).downstreamTaskIds().contains(middle.getId())
                || result.blockedTasks().get(0).downstreamTaskIds().size() >= 2);
        assertTrue(result.criticalPathTitles().contains("Submit income"));
        assertEquals(3, result.criticalPathTitles().size());
    }
}
