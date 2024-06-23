package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.exception.ReviewNotFoundException;
import ar.edu.itba.paw.interfaces.service.ReviewService;
import ar.edu.itba.paw.models.db.Review;
import ar.edu.itba.paw.webapp.form.ReviewForm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import javax.validation.Valid;

@Controller
public class ReviewController {

    private final ReviewService reviewService;

    @Autowired
    public ReviewController(final ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @RequestMapping(path = "/reviews/{id}/edit", method = RequestMethod.GET)
    public ModelAndView editReviewForm(
            @PathVariable("id") final int id,
            @ModelAttribute("review_form") final ReviewForm reviewForm
    ) {
        final ModelAndView mav = new ModelAndView("reviews/edit");
        mav.addObject("review", reviewService.findById(id).orElseThrow(ReviewNotFoundException::new));
        return mav;
    }

    @RequestMapping(path = "/reviews/{id}/edit", method = RequestMethod.POST)
    public ModelAndView editReview(
            @PathVariable("id") final int id,
            @Valid @ModelAttribute("review_form") final ReviewForm reviewForm,
            final BindingResult errors
    ) {
        if (errors.hasErrors()) {
            return editReviewForm(id, reviewForm);
        }

        final Review review = reviewService.findById(id).orElseThrow(ReviewNotFoundException::new);
        reviewService.edit(id, reviewForm.getDescription(), reviewForm.getRating());
        return new ModelAndView("redirect:/products/" + review.getProduct().getId() + "#reviews");
    }

}
