# GenericExceptionHandler
GenericExceptionHandler

The GlobalExceptionHandler now includes:

Centralized Exception Handling:
Validation errors: ValidationException, MethodArgumentNotValidException → HTTP 400
Business logic exceptions: BusinessException → HTTP 422
System errors: Exception → HTTP 500
Authentication errors: BadCredentialsException → HTTP 401
Authorization errors: AccessDeniedException → HTTP 403
Not found errors: UsernameNotFoundException → HTTP 404

Logging for Debugging:
Warning logs for validation, business, and authentication errors
Error logs with stack traces for unexpected system errors
All logs include descriptive messages for monitoring

HTTP Status Code Mapping:
400 Bad Request: Validation and argument errors
401 Unauthorized: Authentication failures
403 Forbidden: Access denied
404 Not Found: User not found
422 Unprocessable Entity: Business logic errors
500 Internal Server Error: System errors

Exception Handling Test Cases
1. Validation Exception Test
Endpoint: GET /api/demo/validation-error - http://localhost:8080/api/demo/validation-error
Input: None
Expected Response (400):
{
  "error": "VALIDATION_ERROR",
  "message": "Invalid input data provided",
  "status": 400,
  "path": "/api/demo/validation-error",
  "timestamp": "2024-01-15T10:30:00"
}

2. Business Exception Test
Endpoint: GET /api/demo/business-error
Input: None
Expected Response (422):
{
  "error": "BUSINESS_ERROR",
  "message": "Business rule violation: Operation not allowed",
  "status": 422,
  "path": "/api/demo/business-error",
  "timestamp": "2024-01-15T10:30:00"
}

3. System Exception Test
Endpoint: GET /api/demo/system-error
Input: None
Expected Response (500):
{
  "error": "INTERNAL_ERROR",
  "message": "An unexpected error occurred",
  "status": 500,
  "path": "/api/demo/system-error",
  "timestamp": "2024-01-15T10:30:00"
}

4. Bean Validation Error Test
Endpoint: POST /api/demo/validate
Input:
{}

Expected Response (400):
{
  "error": "VALIDATION_ERROR",
  "message": "Validation failed",
  "status": 400,
  "path": "/api/demo/validate",
  "timestamp": "2024-01-15T10:30:00",
  "validationErrors": {
    "name": "Name is required"
  }
}

5. Type Mismatch Error Test
Endpoint: GET /api/demo/type-error/invalid
Input: Path parameter invalid (expecting Long)
Expected Response (400):
{
  "error": "TYPE_MISMATCH",
  "message": "Invalid value 'invalid' for parameter 'id'",
  "status": 400,
  "path": "/api/demo/type-error/invalid",
  "timestamp": "2024-01-15T10:30:00"
}

6. Authentication Error Test
Endpoint: POST /login/api -  http://localhost:8080/login/api
Input:
{
  "username": "invalid",
  "password": "wrong"
}

Expected Response (401):
{
  "error": "AUTHENTICATION_ERROR",
  "message": "Invalid username or password",
  "status": 401,
  "path": "/login/api",
  "timestamp": "2024-01-15T10:30:00"
}

7. Valid Request Test
Endpoint: POST /api/demo/validate - http://localhost:8080/api/demo/validate 
Input:
{
  "name": "John"
}
Expected Response (200):
Data is valid: John
