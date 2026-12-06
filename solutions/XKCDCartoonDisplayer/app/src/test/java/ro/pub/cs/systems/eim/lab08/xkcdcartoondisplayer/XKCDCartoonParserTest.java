package ro.pub.cs.systems.eim.lab08.xkcdcartoondisplayer;

import org.junit.Test;

import ro.pub.cs.systems.eim.lab08.xkcdcartoondisplayer.entities.XKCDCartoonInformation;
import ro.pub.cs.systems.eim.lab08.xkcdcartoondisplayer.network.XKCDCartoonDisplayerAsyncTask;

import static org.junit.Assert.assertEquals;

public class XKCDCartoonParserTest {

    @Test
    public void parseCartoonHtml_extractsTitleImageAndNavigationUrls() {
        String html = "<html><body>"
                + "<div id=\"ctitle\">Barrel - Part 1</div>"
                + "<div id=\"comic\"><img src=\"//imgs.xkcd.com/comics/barrel_cropped_(1).jpg\" /></div>"
                + "<a rel=\"prev\" href=\"#\">Prev</a>"
                + "<a rel=\"next\" href=\"/2/\">Next</a>"
                + "</body></html>";

        XKCDCartoonInformation info = XKCDCartoonDisplayerAsyncTask.parseCartoonHtml(html);

        assertEquals("Barrel - Part 1", info.getCartoonTitle());
        assertEquals("https://imgs.xkcd.com/comics/barrel_cropped_(1).jpg", info.getCartoonUrl());
        assertEquals("", info.getPreviousCartoonUrl());
        assertEquals("https://www.xkcd.com/2/", info.getNextCartoonUrl());
    }
}
