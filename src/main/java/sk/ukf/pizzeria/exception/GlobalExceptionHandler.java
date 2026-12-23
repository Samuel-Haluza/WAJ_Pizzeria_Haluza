package sk.ukf.pizzeria.exception;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Hybridný prístup: chyby formulárov riešia Controllery lokálne (BindingResult),
 * všetky ostatné chyby sa tu spracujú globálne do jednotnej chybovej stránky.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public String handleBadRequest(Exception ex, Model model) {
        return showErrorPage(model, 400, "Neplatná požiadavka", "Požiadavka obsahuje neplatnú hodnotu.");
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        // neprihlásený používateľ má byť presmerovaný na prihlásenie, nie na 403
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            throw ex;
        }
        return showErrorPage(model, 403, "Prístup zamietnutý", "Na túto akciu nemáte oprávnenie.");
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler({ObjectNotFoundException.class, EntityNotFoundException.class})
    public String handleObjectNotFound(RuntimeException ex, Model model) {
        return showErrorPage(model, 404, "Záznam sa nenašiel", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public String handlePageNotFound(Exception ex, Model model) {
        return showErrorPage(model, 404, "Stránka neexistuje", "Stránka, ktorú hľadáte, neexistuje.");
    }

    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public String handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, Model model) {
        return showErrorPage(model, 405, "Nepovolená metóda", "Táto akcia nepodporuje použitú HTTP metódu.");
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(InvalidOrderStateException.class)
    public String handleInvalidOrderState(InvalidOrderStateException ex, Model model) {
        return showErrorPage(model, 409, "Akciu nie je možné vykonať", ex.getMessage());
    }

    // @Version – objednávku medzitým zmenil niekto iný (napr. dvaja kuchári naraz)
    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public String handleOptimisticLock(ObjectOptimisticLockingFailureException ex, Model model) {
        return showErrorPage(model, 409, "Objednávka sa medzitým zmenila",
                "Objednávku medzitým upravil niekto iný. Načítajte stránku znova.");
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public String handleServerError(Exception ex, Model model) {
        // detail chyby iba do logu – používateľovi neodhaľujeme interné informácie
        log.error("Neočakávaná chyba", ex);
        return showErrorPage(model, 500, "Chyba servera", "Nastala neočakávaná chyba. Skúste to prosím neskôr.");
    }

    private String showErrorPage(Model model, int statusCode, String errorTitle, String errorMessage) {
        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", errorTitle);
        model.addAttribute("errorMessage", errorMessage);
        return "error/error";
    }
}
