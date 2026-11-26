package com.infowijs.conferences.person.persistence

import com.infowijs.conferences.person.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface UserRepository : JpaRepository<UserEntity, Long> {

    @Query(
        value = """
            SELECT pt.role
            FROM T_USERS u
            JOIN T_PERSONS p ON p.id = u.person_id
            JOIN T_PERSON_TYPES pt ON pt.id = p.person_type_id
            WHERE u.id = :userId
        """,
        nativeQuery = true,
    )
    fun findRoleByUserId(userId: Long): String?

    @Query(
        value = """
            SELECT pc.child_id
            FROM T_USERS u
            JOIN T_PARENT_CHILD pc ON pc.parent_id = u.person_id
            WHERE u.id = :userId
        """,
        nativeQuery = true,
    )
    fun findChildIdsByUserId(userId: Long): List<Long>

    /** Number of parent-child rows between the person behind a user and a child: 0 or 1. */
    @Query(
        value = """
            SELECT COUNT(*)
            FROM T_USERS u
            JOIN T_PARENT_CHILD pc ON pc.parent_id = u.person_id
            WHERE u.id = :userId AND pc.child_id = :childId
        """,
        nativeQuery = true,
    )
    fun countParentChild(userId: Long, childId: Long): Long
}
