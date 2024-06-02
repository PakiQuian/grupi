package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.service.*;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class UserController extends BaseController{

    private final RequestService requestService;
    private final CategoryService categoryService;
    private final CompanyService companyService;
    private final LocationService locationService;

    public UserController(
            final RequestService requestService,
            final CategoryService categoryService,
            final CompanyService companyService,
            final LocationService locationService,
            final UserService userService
    ) {
        super(userService);
        this.requestService = requestService;
        this.categoryService = categoryService;
        this.companyService = companyService;
        this.locationService = locationService;
    }

    @RequestMapping(path = "/my_requests", method = RequestMethod.GET)
    public ModelAndView myRequests(
            @RequestParam(value = "search", required = false) final String search,
            @RequestParam(value = "company_id", required = false) final Integer companyId,
            @RequestParam(value = "location_id", required = false) final Integer locationId,
            @RequestParam(value = "category_id", required = false) final Integer categoryId
    ) {
        final ModelAndView mav = new ModelAndView("user/my_requests");
        final User user = getAuthUser();

        // TODO:Revisar este codigo
        mav.addObject("STATUS_CANCELLED", Pool.Status.CANCELLED);
        mav.addObject("STATUS_WAITING", Pool.Status.WAITING);
        mav.addObject("STATUS_DELIVERING", Pool.Status.DELIVERING);
        mav.addObject("STATUS_FINISHED", Pool.Status.FINISHED);
        mav.addObject("STATUS_PAUSED", Pool.Status.PAUSED);

        mav.addObject("REQUEST_STATUS_ACCEPTED", Request.Status.ACCEPTED);
        mav.addObject("REQUEST_STATUS_REJECTED", Request.Status.REJECTED);
        mav.addObject("REQUEST_STATUS_PENDING", Request.Status.PENDING);
        mav.addObject("REQUEST_STATUS_DELIVERED", Request.Status.DELIVERED);

        QueryArguments conditions = new QueryArguments();
        conditions.put("user.id", user.getId(), QueryCondition.EQUALS, false);
        conditions.put("pool.product.name", search, QueryCondition.ILIKE, false);
        conditions.put("pool.product.company.id", companyId, QueryCondition.EQUALS, false);
        conditions.put("pool.location.id", locationId, QueryCondition.EQUALS, false);
        conditions.put("pool.product.category.id", categoryId, QueryCondition.EQUALS, false);

        mav.addObject("categories", categoryService.getAll());
        mav.addObject("locations", locationService.getAll());
        mav.addObject("requests", requestService.filter(conditions));
        mav.addObject("companies", companyService.getAll());

        return mav;
    }
}
