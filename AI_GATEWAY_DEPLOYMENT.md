# HouseHunta AI Gateway — Deployment Guide

## Overview

The HouseHunta AI Gateway (HH AI Gateway) is a provider-independent LLM integration layer built on the existing
Java Spring Boot HouseHunta backend. It lets administrators connect, configure, test, and dynamically switch
between LLM providers and models without changing AI worker code.

## Architecture Summary

Core components (package `com.househunt.service.ai.gateway`):

| Component | Responsibility |
|-----------|----------------|
| `LlmGateway` | Central entry point: resolve route → execute with fallback → validate → record usage |
| `ProviderRegistry` | Auto-registers all `LlmProvider` beans; resolves provider by DB id/name |
| `ModelRegistry` | CRUD for `hh_ai_models`; capability detection; default model |
| `ModelRouter` | Task-based routing (primary/secondary/fallback chain) from `hh_ai_task_routes` |
| `FallbackManager` | Fallback chain execution with circuit breaker, retryable/non-retryable error handling |
| `PromptManager` | Versioned prompts, variable substitution, activate/rollback |
| `AiRequestRecorder` | Persists `hh_ai_requests` + usage logs + cost |
| `CostCalculator` | Estimated cost from model pricing (input/output per 1M tokens) |
| `TokenUsageTracker` | Persists `hh_ai_usage_logs` |
| `AiResponseValidator` | JSON schema validation + dangerous-content blocking |
| `AesEncryptionService` | AES-256-GCM encryption of API credentials at rest |

Provider adapters (`com.househunt.service.ai.provider`): OpenAI, OpenRouter, Groq, Cerebras (OpenAI-compatible base),
Google Gemini, Anthropic, Ollama, Hugging Face, Custom OpenAI-compatible.

## New Database Tables (Flyway `V32__hh_ai_gateway.sql`)

`hh_ai_models`, `hh_ai_model_capabilities`, `hh_ai_task_routes`, `hh_ai_fallback_routes`,
`hh_ai_prompt_versions`, `hh_ai_requests`, `hh_ai_usage_logs`, `hh_ai_model_health`,
`hh_ai_usage_limits`, `hh_ai_gateway_settings`.

Existing tables reused: `hh_ai_providers`, `hh_ai_prompts`, `hh_ai_settings`, `hh_ai_processing_jobs`,
`hh_ai_worker_logs`. Flyway runs automatically on startup (`spring.flyway.enabled=true`).

## Configuration (`application.properties` / environment)

| Property | Default | Description |
|----------|---------|-------------|
| `ai.provider.openai.base-url` | `https://api.openai.com/v1` | OpenAI base URL |
| `ai.provider.openai.api-endpoint` | (empty) | Override full chat/completions URL |
| `ai.provider.openai.api-key` | (empty) | OpenAI API key |
| `ai.provider.openai.model` | `gpt-4o-mini` | Default model |
| `ai.provider.openai.timeout-seconds` | `60` | Request timeout |
| `ai.provider.openrouter.*` | `https://openrouter.ai/api/v1` | OpenRouter (similar keys) |
| `ai.provider.groq.*` | `https://api.groq.com/openai/v1` | Groq |
| `ai.provider.cerebras.*` | `https://api.cerebras.ai/v1` | Cerebras |
| `ai.provider.custom.*` | (empty) | Custom OpenAI-compatible endpoint |
| `ai.provider.gemini.*` | — | Google Gemini endpoint/key/model |
| `ai.provider.anthropic.*` | `https://api.anthropic.com/v1/messages` | Anthropic |
| `ai.provider.ollama.*` | `http://localhost:11434` | Ollama |
| `ai.provider.huggingface.*` | — | Hugging Face inference |
| `ai.encryption.key` | (derived from JWT_SECRET) | **Base64-encoded 32-byte AES-256 key** (set in production) |
| `ai.health.check.interval-seconds` | `300` | Health check interval |

### Generate an encryption key

```bash
# Add to .env or environment:
AI_ENCRYPTION_KEY=<base64 32-byte key>
```

The gateway can print a generated key via `AesEncryptionService.generateKey()` or you can generate one with:
`openssl rand -base64 32`

## Build & Run

```bash
cd C:\xampp\htdocs\househunt
# Build
./mvnw.cmd compile
# Run tests
./mvnw.cmd test
# Run the application
./mvnw.cmd spring-boot:run
```

The app starts on port 8080. Requires MySQL (database `househunta`) and Redis per existing `application.properties`.

## Admin Dashboard

URL: `webapp/admin/intelligence/ai-gateway.html` (served as static admin page).

Accessible via the Intelligence sidebar → "AI Gateway". Requires `ADMIN` role; all `/api/v1/ai/*` endpoints are
`@PreAuthorize("hasRole('ADMIN')")`.

Endpoints:
- `GET/POST/PUT/DELETE /api/v1/ai/providers` — provider CRUD, toggle, test connection, list types
- `GET/POST/PUT/DELETE /api/v1/ai/models` — model CRUD, toggle, set default, test model
- `GET/POST/PUT/DELETE /api/v1/ai/routes` — task routes + fallback routes, seed default tasks
- `POST /api/v1/ai/playground/test` — interactive model test
- `GET /api/v1/ai/usage/summary` — usage & cost analytics
- `GET/POST /api/v1/ai/usage/limits` — usage limits
- `GET/POST /api/v1/ai/health` — model health, on-demand check
- `GET/POST/PUT/DELETE /api/v1/ai/prompts` — versioned prompt management, activate/rollback

## Worker Integration

Existing workers (`MessageClassificationWorker`, `PropertyExtractionWorker`, etc.) now call through
`AiClientService`, which delegates to `LlmGateway.generateWithPrompt(taskKey=workerName, ...)`. The gateway
resolves provider/model from `hh_ai_task_routes` automatically, so workers never know provider keys, endpoints,
or fallback logic.

Example:
```java
LlmResponse resp = llmGateway.generate("seo_article", systemPrompt, userPrompt, "json");
```

## Security

- API credentials encrypted at rest with AES-256-GCM (`api_key_encrypted`); never returned to the frontend.
- Edit forms show a masked value; the original secret is never exposed.
- All provider calls are server-side (RestTemplate); no keys in browser JS.
- Admin-only access (`@PreAuthorize("hasRole('ADMIN')")`).
- `AiResponseValidator` blocks invalid JSON (for json/structured tasks) and dangerous content (SQL/script patterns).
- Request logging excludes sensitive data.

## Fallback / Resilience

- Configurable retry count, exponential backoff (inherited from `AiOrchestrator` job queue).
- Circuit breaker per provider (opens after 5 consecutive failures, resets after 300s).
- Non-retryable errors (e.g. 401 invalid credentials) are not retried indefinitely.
- The model that actually completed each request is recorded (`provider`, `model`, `fallbackUsed`).

## Testing

New tests in `src/test/java/com/househunt/ai/`:
- `AesEncryptionServiceTest` — encrypt/decrypt roundtrip, key generation
- `CostCalculatorTest` — free/paid/unknown model cost
- `LlmGatewayRoutingTest` — router→fallback→record flow + capability detection

Run: `./mvnw.cmd test -Dtest='AesEncryptionServiceTest,CostCalculatorTest,LlmGatewayRoutingTest'`

Pre-existing integration tests (`MatchAgentIntegrationTest`, `TinderAiBackendApplicationTests`) require a live
MySQL/Redis and may fail in environments without them; these are unrelated to the AI Gateway.

## Notes

- HouseHunta is a Java Spring Boot application (not Laravel). The AI Gateway was implemented in Java to reuse the
  existing infrastructure (RestTemplate, Flyway, JPA, Redis, JWT, Spring Security).
- Do not hardcode a permanent free-model list: administrators control `is_free`, pricing, and availability per model
  via the dashboard.
- Free models can be exhausted; respect administrator-configured spending limits before falling back to paid models.
