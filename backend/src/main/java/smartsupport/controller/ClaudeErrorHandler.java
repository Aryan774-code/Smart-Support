package smartsupport.controller;

import com.anthropic.errors.AnthropicIoException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.NotFoundException;
import com.anthropic.errors.PermissionDeniedException;
import com.anthropic.errors.RateLimitException;
import com.anthropic.errors.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import smartsupport.dto.ErrorResponse;

/** Turns Claude API failures into messages the chat can show. */
@RestControllerAdvice
public class ClaudeErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ClaudeErrorHandler.class);

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> unauthorized(UnauthorizedException e) {
        return error(e, "Claude rejected the API key. Close the app and open \"Smart Support: change API key\" from your app menu.");
    }

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> denied(PermissionDeniedException e) {
        return error(e, "This API key is not allowed to do that. Check its workspace in the Claude Console.");
    }

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> notFound(NotFoundException e) {
        return error(e, "The model in application.properties is not available to this API key.");
    }

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> rateLimited(RateLimitException e) {
        return error(e, "Rate or spend limit reached. Wait a little, or check Limits in the Claude Console.");
    }

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> service(AnthropicServiceException e) {
        // The API reports an empty balance as a general request error, so its text is the only signal.
        if (e.statusCode() == 402 || String.valueOf(e.getMessage()).contains("credit balance is too low")) {
            return error(e, "The Console organization this API key belongs to has no usable credits. "
                    + "Check that your promotional credits are in the same organization: "
                    + "https://platform.claude.com/spending/billing");
        }
        return error(e, "Claude returned an error (HTTP " + e.statusCode() + "). See the backend log.");
    }

    @ExceptionHandler
    public ResponseEntity<ErrorResponse> network(AnthropicIoException e) {
        return error(e, "Could not reach the Claude API. Check your internet connection.");
    }

    private static ResponseEntity<ErrorResponse> error(Exception e, String message) {
        log.warn("Claude API call failed: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(new ErrorResponse(message));
    }
}
