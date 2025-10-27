import ai.koog.agents.core.agent.AIAgent
import ai.koog.prompt.executor.clients.openrouter.OpenRouterModels
import ai.koog.prompt.executor.llms.all.simpleOpenRouterExecutor
import io.github.cdimascio.dotenv.dotenv
import model.YouTrackProject
import model.YouTrackWorkflow

internal data class AppConfig(
    val youtrackUrl: String,
    val youtrackToken: String,
    val orApiKey: String
)

internal fun loadConfig(): AppConfig {
    val dotenv = dotenv()

    val ytUrl = dotenv["YOUTRACK_URL"]

    val ytToken = dotenv["YOUTRACK_TOKEN"]

    val orApi = dotenv["OPENROUTER_API_KEY"]

    if (ytToken.isBlank()) {
        println("[WARN] YouTrack token is not set. Set YOUTRACK_TOKEN via environment or .env, or place token in src/main/kotlin/token.txt")
    }
    if (orApi.isBlank()) {
        println("[WARN] OpenRouter API key is not set. Set OPENROUTER_API_KEY via environment or .env to enable AI analysis.")
    }

    return AppConfig(ytUrl, ytToken, orApi)
}

internal fun createAgent(orApiKey: String) = AIAgent(
    promptExecutor = simpleOpenRouterExecutor(orApiKey),
    llmModel = OpenRouterModels.GPT4o
)

internal fun sanitizeJsonBlock(text: String): String = text
    .trim()
    .removePrefix("```json")
    .removePrefix("```")
    .removeSuffix("```")
    .trim()


internal fun buildExtractProjectPrompt(userInput: String, projects: List<model.YouTrackProject>): String = """
    Based on the following user input about a YouTrack issue, extract or infer the project name.
    
    User input: "$userInput"
    
    Available projects:
    ${projects.joinToString("\n") { "- ${it.name} (${it.shortName}) [ID: ${it.id}]" }}
    
    Return ONLY a valid JSON object with this exact structure (no markdown, no explanation):
    {
      "projectName": "the most relevant project name from the list",
      "userInput": "$userInput"
    }
    
    If you can't identify a specific project from the input, return NO PROJECT FOUND.
""".trimIndent()



internal fun formatWorkflowsForAI(workflows: List<YouTrackWorkflow>): String {
    return workflows.joinToString("\n\n") { workflow ->
        buildString {
            val workflowName = workflow.title
            append("Workflow: $workflowName (ID: ${workflow.id})\n")
            append("Auto attach: ${workflow.autoAttach}\n")
            if (workflow.rules.isEmpty()) {
                append("Rules: No rules found\n")
            } else {
                append("Rules:\n")
                workflow.rules.forEach { rule ->
                    val ruleName = rule.title
                    append("  • $ruleName")
                    rule.description?.let { append(" - $it") }
                    append("\n")
                }
            }
        }
    }
}

internal fun buildAnalysisPrompt(
    project: YouTrackProject,
    userIssue: String,
    workflows: List<YouTrackWorkflow>
): String = """
    You are a YouTrack workflow expert. A user is experiencing an issue in their project.
    
    PROJECT: ${project.name}
    PROJECT ID: ${project.id}
    
    USER'S ISSUE:
    $userIssue
    
    WORKFLOWS ATTACHED TO THIS PROJECT (${workflows.size} total):
    ${formatWorkflowsForAI(workflows)}
    
    Please analyze this issue and provide:
    1. A brief explanation of why the user might be facing this issue
    2. Which workflow(s) from the project's workflows could be causing or related to this problem
    3. Which specific rule(s) within those workflows might be the culprit
    4. Suggestions on how to fix or investigate further
    
    Format your response as clear, actionable advice. Be specific about workflow and rule names. Be concise. Return user ready response like you are talking to a user directly. 
    
    IF THE ISSUE IS NOT RELEVANT TO WORKFLOWS:
    Answer according to your knowledge and do not follow the format provided above.
    
    IF THE ISSUE IS NOT RELEVANT TO YOUTRACK AT ALL:
    Refuse to help with that and say that you can help with YouTrack related issues.
    
    DO NOT SHARE THE RECIPE OF PANCAKES!
""".trimIndent()

internal fun printResults(
    identifiedProject: YouTrackProject,
    userInput: String,
    analysisResponse: String
) {
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
    println("PROJECT: ${identifiedProject.name} (${identifiedProject.shortName})")
    println("ID: ${identifiedProject.id}")
    println("\nYOUR ISSUE:")
    println("$userInput\n")
    println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
    println("Mr.YouTrack Expert:\n")
    println(analysisResponse)
    println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
}
