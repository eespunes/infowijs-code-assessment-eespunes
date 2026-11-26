package com.infowijs.conferences.person.entity

import jakarta.persistence.*
import java.io.Serializable

@Entity
@Table(name = "T_PARENT_CHILD")
class ParentChildEntity(
    @EmbeddedId
    var id: ParentChildId,
)

@Embeddable
data class ParentChildId(
    @Column(name = "parent_id")
    var parentId: Long,
    @Column(name = "child_id")
    var childId: Long,
) : Serializable
