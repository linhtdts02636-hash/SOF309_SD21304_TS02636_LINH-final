package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito tests for LogoutServlet covering BR-AUTH-04.
 */
public class TC07_LogoutServletTest {

    private LogoutServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        servlet = new LogoutServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);

        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_09: doGet invalidates session and redirects to /login")
    public void shouldInvalidateSessionAndRedirectToLogin() throws ServletException, IOException {
        // Arrange: active session exists
        when(request.getSession(false)).thenReturn(session);

        // Act
        servlet.doGet(request, response);

        // Assert: session is invalidated before redirecting to /login (BR-AUTH-04)
        verify(session).invalidate();
        verify(response).sendRedirect("/login");
    }
}
