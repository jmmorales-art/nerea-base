# HTTP error contract

Spring MVC renders [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457.html) responses
as application/problem+json. This replaces the original ApiError record. Clients
should branch on HTTP status and code. Messages may change.

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "The user was not found.",
  "instance": "/test/users/missing",
  "code": "USER_NOT_FOUND"
}
```

This example uses Accept-Language: en. The example route belongs to a test controller. There is no public Identity API yet.
The standard title follows the status. ApiProblemDetails sets the type explicitly,
adds a stable code and resolves public text from message bundles. MVC supplies
the request path for instance and excludes query parameters. Keep sensitive data
out of paths. The old timestamp, message, error and path fields are retired.

| HTTP | Stable code | Meaning |
|---|---|---|
| 400 | MALFORMED_REQUEST | Unreadable request body |
| 400 | MISSING_PARAMETER | Required request parameter absent |
| 400 | INVALID_PARAMETER | Argument conversion failed |
| 400 | VALIDATION_ERROR | MVC input validation failed |
| 400 | INVALID_REQUEST | Unclassified bad request |
| 401 | UNAUTHORIZED | Authentication required |
| 403 | FORBIDDEN | Access denied |
| 404 | RESOURCE_NOT_FOUND | Missing route or resource |
| 404 | USER_NOT_FOUND | Identity lookup failed |
| 405 | METHOD_NOT_ALLOWED | Method unavailable, preserve Allow |
| 406 | NOT_ACCEPTABLE | Requested representation unavailable |
| 408 | REQUEST_TIMEOUT | Request timeout |
| 409 | CONFLICT | Conflict with current resource state |
| 410 | GONE | Resource no longer available |
| 412 | PRECONDITION_FAILED | Request precondition failed |
| 413 | PAYLOAD_TOO_LARGE | Size exception handled by MVC |
| 415 | UNSUPPORTED_MEDIA_TYPE | Input format unsupported, preserve Accept |
| 422 | UNPROCESSABLE_CONTENT | Request content cannot be processed |
| 429 | TOO_MANY_REQUESTS | Request rate exceeded |
| Other 4xx | HTTP_ERROR | No more specific HTTP classification |
| 5xx | INTERNAL_ERROR | Server failure, including unexpected exceptions (500) |

## Request flow

1. A lookup returns an empty Optional. UserService throws UserNotFoundException
   with the lookup value named userId, username or email. BusinessException
   retains a stable ErrorCode and a Map.copyOf snapshot. It uses only the code
   for getMessage(). Use immutable scalar values. The snapshot is shallow and
   rejects null keys and values. Never store passwords, credentials or tokens.
2. Spring evaluates advice in ascending order. Identity at order 0 maps this
   exception to 404 and emits a single functional diagnostic at DEBUG.
   Even FULL reports only approved field metadata. The
   lowest-precedence global advice handles MVC exceptions and unexpected failures.
   The standard MVC handler processes ResponseStatusException. The fallback
   checks merged @ResponseStatus metadata on the exception class, including
   the value/code alias, before selecting 500. Neither reason nor exception
   text is used as public detail. An unannotated, unmapped exception gets 500.
   A generic 409 conveys no assumption about duplicate users or persistence.
3. ApiProblemDetails receives the status, code, locale and writable headers.
   Both handlers reuse the same status in the HTTP response and document.
   No context values or exception messages are passed to MessageSource.
   The global handler copies Spring headers before adding language metadata.
4. Spring fills instance with the request path. Keep secrets out of paths.
   The contract covers MVC responses that can still be written. Filters,
   container failures and committed responses are outside this scope.

## Locale selection and fallback

WebConfig enables typed I18nProperties and LoggingProperties and imports the
shared renderer and logger. AcceptHeaderLocaleResolver uses the supported
locales in application.yaml and Accept-Language preferences. For example,
en-GB selects en and fr, en;q=0.8 selects en. Without a supported preference
the configured default applies. The default must be in the supported list.

Spring's MessageSource loads UTF-8 module catalogs. Empty root bundles enable
Boot discovery without forcing Spanish when the configured default changes.
The client can translate by code independently, for example USER_NOT_FOUND.
For a missing or blank translation, first use common.error (title) or
common.fallback (detail) in the requested language. Only when that fails
are both fields resolved together in the default language. Error is the last
emergency text. Content-Language identifies the resolved language.
Vary includes Accept-Language alongside previous cache selectors.

## Add an error or module

1. Implement ErrorCode in a module enum. Assign an explicit, globally unique
   public value and a module-prefixed messageKey. A renamed Java constant must
   retain the public value. Register the enum and approved values in MessageCatalogTest.
2. Extend BusinessException in the module application package and supply its enum
   constant. Use the no-context constructor or named immutable context. Keep
   Spring and HTTP out of the application exception. Test the throwing use case.
3. Add a specific @ExceptionHandler in the module's @RestControllerAdvice with
   @Order(0). Follow IdentityExceptionHandler. Use one status for the renderer
   and ResponseEntity. Send functional diagnostics once. Avoid overlapping advice.
4. Add the detail key in each module catalog and common.title.<status> for a new
   status in every common catalog. Extend the status checks in MessageCatalogTest.
   For a new module, add i18n/<module>/messages to spring.messages.basename,
   create a comment-only messages.properties and a messages_<locale>.properties
   per language. Add the module to the catalog test.
5. Test the module response together with global advice, including precedence,
   HTTP status, headers, language and absence of internal values.

## Add a language

For example, create messages_fr.properties in each module under
src/main/resources/i18n. Translate all keys, including common titles and both
fallback keys. Add fr to nerea.i18n.supported-locales, restart and run the
catalog and MVC tests. Optionally select fr as the default. No Java selection
logic changes are required. Use language-only tags for general regional fallback.
Catalog checks read each file directly so missing translations cannot hide behind
runtime fallback. See [local configuration](local-development.md) for logging.
