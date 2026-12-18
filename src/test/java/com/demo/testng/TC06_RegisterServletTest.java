package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito tests for RegisterServlet covering BR-AUTH-04.
 */
public class TC06_RegisterServletTest {

    private AuthService authService;
    private RegisterServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        servlet = new RegisterServlet(authService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: doGet forwards to register.jsp")
    public void shouldForwardToRegisterPageOnGet() throws ServletException, IOException {
        // Arrange
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);

        // Act
        servlet.doGet(request, response);

        // Assert
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_07: doPost valid registration redirects to /login?registered=true")
    public void shouldRedirectToLoginAfterSuccessfulRegistration() throws ServletException, IOException {
        // Arrange: valid form parameters
        when(request.getParameter("username")).thenReturn("newuser");
        when(request.getParameter("email")).thenReturn("newuser@petspa.vn");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(authService.register("newuser", "newuser@petspa.vn", "Pass1234", "Pass1234"))
                .thenReturn(new User(10, "newuser", "newuser@petspa.vn", "Pass1234", "USER", true));

        // Act
        servlet.doPost(request, response);

        // Assert: BR-AUTH-04 redirects to /login?registered=true
        verify(response).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_NG_08: doPost validation error sets error and forwards to register.jsp")
    public void shouldForwardWithErrorOnInvalidRegistration() throws ServletException, IOException {
        // Arrange: AuthService rejects invalid email
        when(request.getParameter("username")).thenReturn("newuser");
        when(request.getParameter("email")).thenReturn("bad-email");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(authService.register("newuser", "bad-email", "Pass1234", "Pass1234"))
                .thenThrow(new IllegalArgumentException("Email không đúng định dạng"));
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);

        // Act
        servlet.doPost(request, response);

        // Assert: error attribute is passed back to register.jsp
        verify(request).setAttribute("error", "Email không đúng định dạng");
        verify(dispatcher).forward(request, response);
    }
}
