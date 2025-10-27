package model

import kotlinx.serialization.Serializable

@Serializable
data class YouTrackProject(
    val id: String,
    val name: String,
    val shortName: String? = null,
    val description: String? = null
)

@Serializable
data class YouTrackWorkflow(
    val id: String,
    val title: String? = null,
    val autoAttach: Boolean? = null,
    val rules: List<YouTrackWorkflowRule> = emptyList(),
)

@Serializable
data class YouTrackWorkflowRule(
    val description: String? = null,
    val title: String? = null
)

@Serializable
data class ProjectResponse(
    val projectName: String,
    val userInput: String
)
