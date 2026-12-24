package com.rumpus.common.views.Component;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.views.Html.AbstractHtmlObject;

abstract public class AbstractTile extends AbstractComponent {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(AbstractTile.class);

    public static final String TILE_TYPE_DELIMITER = "::";
    public static final String ANCESTOR_ATTRIBUTE = "ancestor";
    public static final String PARENT_ATTRIBUTE = "parent";
    public static final String CHILD_ATTRIBUTE = "child";
    public static final String CONTAINER_ATTRIBUTE = "container";
    public static final String TITLE_ATTRIBUTE = "title";
    public static final String SUBTITLE_ATTRIBUTE = "subtitle";

    public enum TileType {
        EMPTY("empty"), // Empty tile
        ANCESTOR("ancestor"), // Top level tile
        PARENT("parent"), // Parent tile for containing children tiles
        CHILD("child"), // child tile for containing tile components, ie title and subtitle
        CONTAINER("container"); // tile container for containing more tiles

        private String type;

        TileType(String type) {
            this.type = type;
        }

        public String getType() {
            return this.type;
        }

        public static TileType fromString(String type) {
            for (TileType tileType : TileType.values()) {
                if (tileType.getType().equals(type)) {
                    return tileType;
                }
            }
            return null;
        }
    }

    public abstract class AbstractTileComponentPart extends AbstractComponentPart {
        public AbstractTileComponentPart(AbstractComponentPart.ComponentPartType partType,
                String body) {
            super(partType, body);
        }

        public static AbstractComponentPart createTitle(String body) {
            AbstractComponentPart part = new AbstractTileComponentPart.Title(body);
            part.setHtmlTagType(AbstractHtmlObject.HtmlTagType.P);
            return part;
        }

        public static AbstractComponentPart createSubtitle(String body) {
            AbstractComponentPart part = new AbstractTileComponentPart.Title(body);
            part.setHtmlTagType(AbstractHtmlObject.HtmlTagType.P);
            return part;
        }

        public static AbstractComponentPart createLink(String body, String link) {
            AbstractComponentPart part = new AbstractTileComponentPart.Link(body, link);
            part.setHtmlTagType(AbstractHtmlObject.HtmlTagType.A);
            return part;
        }
    }

    /**
     * The type of tile.
     */
    private TileType tileType;

    /**
     * Constructor for Parent Tile.
     * <p>
     * This will create a parent tile with children tiles in the article container.
     *
     * @param name
     *            the name of the Class
     * @param componentName
     *            the name of the component
     * @param tileType
     *            the type of tile
     * @param tileComponents
     *            the tile components, ie title and subtitle, as a String separated
     *            by the default delimiter. Example: "title,subtitle" the default
     *            delimiter is ",".
     */
    public AbstractTile(
            String componentName,
            TileType tileType,
            String tileComponents) {
        super(
                componentName,
                AbstractComponent.ComponentType.TILE,
                tileComponents,
                HtmlTagType.DIV,
                "",
                AbstractComponent.DEFAULT_DELIMITER);
        this.tileType = tileType;
    }

    @Override
    public void setChildrenForComponent() {
        LOGGER.infoLevel("AbstractTile::setChildrenForComponent()");
        final String[] tileTypeAndComponentArray = super.componentAsString
                .split(TILE_TYPE_DELIMITER);
        LOGGER.infoLevel(tileTypeAndComponentArray);
        if (tileTypeAndComponentArray.length > 0) {
            final TileType extractedTileType = TileType
                    .fromString(tileTypeAndComponentArray[0].strip());
            if (extractedTileType == TileType.ANCESTOR) {
                this.setHtmlTagType(AbstractHtmlObject.HtmlTagType.DIV);
                this.setHtmlAttributes(
                        super.componentAttributeManager.get(AbstractTile.ANCESTOR_ATTRIBUTE));
            } else if (extractedTileType == TileType.PARENT) {
                this.setHtmlTagType(AbstractHtmlObject.HtmlTagType.DIV);
                this.setHtmlAttributes(
                        super.componentAttributeManager.get(AbstractTile.PARENT_ATTRIBUTE));
            } else if (extractedTileType == TileType.CHILD) {
                this.setHtmlTagType(AbstractHtmlObject.HtmlTagType.DIV);
                this.setHtmlAttributes(
                        super.componentAttributeManager.get(AbstractTile.CHILD_ATTRIBUTE));
                for (AbstractHtmlObject child : this.createChildBody()) {
                    this.addChild(child);
                }
            } else if (extractedTileType == TileType.CONTAINER) {
                this.setHtmlTagType(AbstractHtmlObject.HtmlTagType.DIV);
                this.setHtmlAttributes(
                        super.componentAttributeManager.get(AbstractTile.CONTAINER_ATTRIBUTE));
            } else if (extractedTileType == null) {
                LOGGER.infoLevel("TileType is EMPTY. TileType: 'null'");
            } else {
                LOGGER.infoLevel("TileType is not valid. TileType: ", extractedTileType.toString());
            }
        } else {
            LOGGER.infoLevel("tileTypeAndComponentArray.length is not greater than 0. Length: ",
                    String.valueOf(tileTypeAndComponentArray.length),
                    " Consider looking at delimiter.");
        }
    }

    private java.util.List<AbstractHtmlObject> createChildBody() {
        // create tile components, ie title and subtitle
        final String[] tileComponentsArray = super.componentAsString.split(super.defaultDelimiter);
        java.util.List<AbstractHtmlObject> childElementList = new java.util.ArrayList<>();
        for (int tileComponentsArrayIndex = 0; tileComponentsArrayIndex < tileComponentsArray.length; tileComponentsArrayIndex++) {
            // LOGGER.infoLevel("Tile component: " +
            // tileComponentsArray[tileComponentsArrayIndex]);
            final String[] tileComponentAndLink = tileComponentsArray[tileComponentsArrayIndex]
                    .split(AbstractComponent.DEFAULT_LINK_DELIMITER);
            AbstractHtmlObject htmlObject = null;
            if (tileComponentAndLink.length == 1) {
                if (tileComponentsArrayIndex == 0) { // this is a title, not a subtitle
                    String[] typeAndTitleArray = tileComponentAndLink[0]
                            .split(AbstractTile.TILE_TYPE_DELIMITER);
                    if (typeAndTitleArray.length != 2) {
                        LOGGER.infoLevel("typeAndTitleArray.length is not 2. Length: ",
                                String.valueOf(typeAndTitleArray.length),
                                " Consider looking at delimiter.");
                        continue;
                    }
                    htmlObject = AbstractTileComponentPart
                            .createTitle(typeAndTitleArray[1].strip());
                    htmlObject.setHtmlAttributes(
                            super.componentAttributeManager.get(AbstractTile.TITLE_ATTRIBUTE));
                } else { // this is a subtitle, not a title
                    htmlObject = AbstractTileComponentPart
                            .createTitle(tileComponentAndLink[0].strip());
                    htmlObject.setHtmlAttributes(
                            super.componentAttributeManager.get(AbstractTile.SUBTITLE_ATTRIBUTE));
                }
            } else if (tileComponentAndLink.length == 2) {
                if (tileComponentsArrayIndex == 0) { // this is a title, not a subtitle
                    String[] typeAndTitleArray = tileComponentAndLink[0]
                            .split(AbstractTile.TILE_TYPE_DELIMITER);
                    if (typeAndTitleArray.length != 2) {
                        LOGGER.infoLevel("typeAndTitleArray.length is not 2. Length: ",
                                String.valueOf(typeAndTitleArray.length),
                                " Consider looking at delimiter.");
                        continue;
                    }
                    htmlObject = AbstractTileComponentPart.createLink(typeAndTitleArray[1].strip(),
                            tileComponentAndLink[1].strip());
                    htmlObject.setHtmlAttributes(
                            super.componentAttributeManager.get(AbstractTile.TITLE_ATTRIBUTE));
                } else { // this is a subtitle, not a title
                    htmlObject = AbstractTileComponentPart.createLink(
                            tileComponentAndLink[0].strip(), tileComponentAndLink[1].strip());
                    htmlObject.setHtmlAttributes(
                            super.componentAttributeManager.get(AbstractTile.SUBTITLE_ATTRIBUTE));
                }
            } else {
                LOGGER.infoLevel("titleComponentAndLink.length is not 1 or 2. Length: ",
                        String.valueOf(tileComponentAndLink.length),
                        " Consider looking at delimiter.");
                continue;
            }
            childElementList.add(htmlObject);
        }
        return childElementList;
    }
}
