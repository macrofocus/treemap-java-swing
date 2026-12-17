import com.treemap.*;
import com.treemap.algorithm.Algorithm;
import com.treemap.algorithm.AlgorithmFactory;
import com.treemap.rendering.Rendering;
import com.treemap.rendering.RenderingFactory;
import com.treemap.settings.TreeMapColumnSettings;
import com.treemap.settings.TreeMapSettings;
import org.jetbrains.annotations.NotNull;
import org.mkui.colormap.MutableColorMap;
import org.mkui.font.crossplatform.CPFont;
import com.treemap.HorizontalAlignment;
import com.treemap.VerticalAlignment;
import org.mkui.palette.FixedPalette;
import org.mkui.palette.PaletteFactory;
import org.mkui.selection.SelectionProperty;
import org.mkui.selection.SingleSelectionProperty;
import org.mkui.swing.HierarchicalComboBox;
import org.mkui.swing.Orientation;
import org.mkui.swing.SingleSelectionComboBoxModel;
import org.molap.dataframe.DataFrame;
import org.molap.dataframe.JsonDataFrame;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class Demo {
    public static void main(String[] args) throws IOException {
        // tag::licence[]
        // The licence of the library (an app key from the App keys section of the account on treemap.com); without one, the views are marked
        // com.macrofocus.licensing.MacrofocusLicensing.INSTANCE.register("MFL1.eyJ...");
        // end::licence[]

        // tag::model[]
        InputStream inputStream = Demo.class.getResourceAsStream("Forbes Global 2000 - 2021.json");
        DataFrame<Integer,String,Object> dataFrame = JsonDataFrame.fromInputStream(inputStream);
        AbstractTreeMap<Integer,String> treeMap = new DefaultTreeMap<>(dataFrame);

        TreeMapModel<AbstractTreeMapNode<Integer, String>, Integer, String> model = treeMap.getModel();
        TreeMapSettings<String> settings = model.getSettings();

        // General
        settings.setRendering(RenderingFactory.FLAT);

        // Group by
        settings.setGroupByColumns(Arrays.asList("Sector", "Industry"));

        // Size
        settings.setSizeColumn("Market Value");

        // Color
        settings.setColorColumn("Profits");
        TreeMapColumnSettings profitsSettings = settings.getColumnSettings("Profits");
        final FixedPalette negpos = PaletteFactory.Companion.getInstance().get("negpos").getPalette();
        final MutableColorMap colorMap = model.getColorMap("Profits");
        colorMap.setPalette(negpos);
        colorMap.getInterval().setValue(-63.93, 127.86);

        treeMap.getView().setShowTiming(true);

        // Label
        TreeMapColumnSettings companySettings = settings.getColumnSettings("Company");
        companySettings.setLabelingFont(new CPFont(new Font("Helvetica", Font.PLAIN, 9)).getNativeFont()); // 9 points is the minimum size that will be displayed
        companySettings.setLabelingMinimumCharactersToDisplay(5);
        companySettings.setLabelingResizeTextToFitShape(true);
        companySettings.setLabelingVerticalAlignment(VerticalAlignment.Center);
        companySettings.setLabelingHorizontalAlignment(HorizontalAlignment.Center);
        // end::model[]

        // tag::component[]
        JPanel configuration = createConfiguration(model, settings);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, true, configuration, treeMap.getComponent().getNativeComponent());

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(createGroupBy(Orientation.Horizontal, model, settings), BorderLayout.NORTH);
        mainPanel.add(splitPane);

        JFrame frame = new JFrame("TreeMap");

        frame.getContentPane().add(mainPanel);
        frame.setSize(1024, 768);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        // end::component[]
    }

    @NotNull
    private static JPanel createConfiguration(TreeMapModel<AbstractTreeMapNode<Integer, String>, Integer, String> model, TreeMapSettings<String> settings) {
        JPanel configuration = new JPanel();
        configuration.setLayout(new BoxLayout(configuration, BoxLayout.PAGE_AXIS));

        configuration.add(createGroupBy(Orientation.Vertical, model, settings));
        configuration.add(createSizeComboBox(model, settings));
        configuration.add(createColorComboBox(model, settings));
        configuration.add(createAlgorithmComboBox(settings.getDefaultColumnSettings()));
        configuration.add(createRenderingComboBox(settings));
        configuration.add(Box.createGlue());
        return configuration;
    }

    // tag::groupby[]
    @NotNull
    private static HierarchicalComboBox<String> createGroupBy(Orientation orientation, TreeMapModel<AbstractTreeMapNode<Integer, String>, Integer, String> model, TreeMapSettings<String> settings) {
        final HierarchicalComboBox<String> groupBy = new HierarchicalComboBox<String>(orientation, new SelectionProperty<>(settings.getGroupByColumnsSelection()), model.getGroupByColumns()) {
            @Override
            public Dimension getMaximumSize() {
                return super.getPreferredSize();
            }
        };
        groupBy.setBorder(BorderFactory.createTitledBorder("Group by"));
        groupBy.setAlignmentX(0);
        return groupBy;
    }
    // end::groupby[]

    /**
     * A component under a title. The border is set on a panel around the component rather than on the component: the
     * macOS look and feel ignores the border of a JComboBox, which then collapses under its title.
     */
    private static JPanel titled(String title, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(component);
        panel.setAlignmentX(0);
        return panel;
    }

    // tag::size[]
    private static JComponent createSizeComboBox(TreeMapModel<AbstractTreeMapNode<Integer, String>, Integer, String> model, TreeMapSettings<String> settings) {
        final JComboBox<String> sizeComboBox = new JComboBox<String>(new SingleSelectionComboBoxModel<String>(new SingleSelectionProperty<>(settings.getSizeColumnSelection()), model.getSizeColumns())) {
            @Override
            public Dimension getMaximumSize() {
                return super.getPreferredSize();
            }
        };
        return titled("Size", sizeComboBox);
    }
    // end::size[]

    private static JComponent createColorComboBox(TreeMapModel<AbstractTreeMapNode<Integer, String>, Integer, String> model, TreeMapSettings<String> settings) {
        final JComboBox<String> sizeComboBox = new JComboBox<String>(new SingleSelectionComboBoxModel<String>(new SingleSelectionProperty<>(settings.getColorColumnSelection()), model.getColorColumns())) {
            @Override
            public Dimension getMaximumSize() {
                return super.getPreferredSize();
            }
        };
        return titled("Color", sizeComboBox);
    }

    private static JComponent createAlgorithmComboBox(TreeMapColumnSettings settings) {
        final JComboBox<Algorithm> algorithmComboBox = new JComboBox<Algorithm>(new SingleSelectionComboBoxModel<>(settings.getAlgorithmProperty(), AlgorithmFactory.getInstance().getEntries())) {
            @Override
            public Dimension getMaximumSize() {
                return super.getPreferredSize();
            }
        };
        return titled("Algorithm", algorithmComboBox);
    }

    private static JComponent createRenderingComboBox(TreeMapSettings<String> settings) {
        final JComboBox<Rendering> renderingComboBox = new JComboBox<Rendering>(new SingleSelectionComboBoxModel<>(new SingleSelectionProperty<>(settings.getRenderingSelection()), RenderingFactory.getInstance().getEntries())) {
            @Override
            public Dimension getMaximumSize() {
                return super.getPreferredSize();
            }
        };
        return titled("Rendering", renderingComboBox);
    }
}
