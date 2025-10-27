import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import model.ProjectResponse


fun main(args: Array<String>) = runBlocking {
    println("=== YouTrack Workflow Issue Analyzer ===\n")


    val config = loadConfig()
    val youtrackClient = YouTrackClient(config.youtrackUrl, config.youtrackToken)


    try {
        //day tekst
        val userInput = if (args.isNotEmpty()) {
            args.joinToString(" ")
        } else {
            println("\nDescribe the issue you're facing in YouTrack:")
            readlnOrNull()?.takeIf { it.isNotBlank() } ?: run {
                println("No input provided")
                return@runBlocking
            }
        }
        println("\nThinking...\n")

        val projects = youtrackClient.getProjects()
        //IIshka
        val aiAgent1 = createAgent(config.orApiKey)
        val extractProjectPrompt = buildExtractProjectPrompt(userInput, projects)
        val projectExtractionResponse = aiAgent1.run(extractProjectPrompt)
        val cleanedProjectResponse = sanitizeJsonBlock(projectExtractionResponse)
        val json = Json { ignoreUnknownKeys = true }
        val projectResponse = json.decodeFromString<ProjectResponse>(cleanedProjectResponse)

        //Nashel
        val identifiedProject = projects.find {
            it.name.equals(projectResponse.projectName, ignoreCase = true) ||
            it.shortName?.equals(projectResponse.projectName, ignoreCase = true) == true
        }

        if (identifiedProject == null || identifiedProject.name == "NO PROJECT FOUND") {
            println("Could not identify a valid project")
            return@runBlocking
        }

        val projectWorkflows = youtrackClient.getProjectWorkflows(identifiedProject.id)
        if (projectWorkflows.isEmpty()) {
            println("No workflows found in YouTrack. The issue might not be workflow-related.")
        }

        //Snova IIshka
        val aiAgent2 = createAgent(config.orApiKey)
        val analysisPrompt = buildAnalysisPrompt(identifiedProject, projectResponse.userInput, projectWorkflows)
        val analysisResponse = aiAgent2.run(analysisPrompt)

        //Otvet
        printResults(identifiedProject, userInput, analysisResponse)

    } catch (e: Exception) {
        println("Error: ${e.message}")
        e.printStackTrace()
    } finally {
        youtrackClient.close()
    }
}

