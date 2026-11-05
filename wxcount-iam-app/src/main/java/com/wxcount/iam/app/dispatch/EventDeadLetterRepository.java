/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.app.dispatch;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventDeadLetterRepository extends JpaRepository<EventDeadLetter, Long> {

  List<EventDeadLetter> findByEventId(String eventId);
}
