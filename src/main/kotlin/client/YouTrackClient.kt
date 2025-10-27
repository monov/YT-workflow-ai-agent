import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import model.YouTrackProject
import model.YouTrackWorkflow
import kotlin.collections.emptyList

class YouTrackClient(
    private val baseUrl: String,
    private val token: String
) {
    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                prettyPrint = true
            })
        }
    }

    suspend fun getProjects(): List<YouTrackProject> {
        return try {
            client.get("$baseUrl/api/admin/projects") {
                header("Authorization", "Bearer $token")
                header("Accept", "application/json")
                parameter("fields", "id,name,shortName,description")
            }.body()
        } catch (e: Exception) {
            println("Error fetching projects: ${e.message}")
            emptyList()
        }
    }


    suspend fun getProjectWorkflows(projectId: String): List<YouTrackWorkflow> {
        return try {
            val workflowUsages: List<YouTrackWorkflow> = client.get("$baseUrl/api/admin/projects/$projectId/workflows") {
                header("Authorization", "Bearer $token")
                parameter("fields", "id")  // only IDs are returned here
            }.body()

            workflowUsages.map { usage ->
                client.get("$baseUrl/api/admin/workflows/${usage.id}") {
                    header("Authorization", "Bearer $token")
                    parameter("fields", "id,title,autoAttach,rules(title,description)")
                }.body<YouTrackWorkflow>()
            }

        } catch (e: Exception) {
            println("Error fetching workflows for project $projectId: ${e.message}")
            emptyList()
        }
    }

    fun close() {
        client.close()
    }
}