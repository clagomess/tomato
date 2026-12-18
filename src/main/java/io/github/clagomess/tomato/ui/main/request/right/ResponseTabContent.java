package io.github.clagomess.tomato.ui.main.request.right;

import io.github.clagomess.tomato.dto.ResponseDto;
import io.github.clagomess.tomato.dto.key.TabKey;
import io.github.clagomess.tomato.dto.table.KeyValueTMDto;
import io.github.clagomess.tomato.io.http.MediaType;
import io.github.clagomess.tomato.ui.component.*;
import io.github.clagomess.tomato.ui.component.svgicon.boxicons.BxDotsVerticalRoundedIcon;
import io.github.clagomess.tomato.ui.component.svgicon.boxicons.BxDownloadIcon;
import io.github.clagomess.tomato.ui.component.svgicon.boxicons.BxsMagicWandIcon;
import io.github.clagomess.tomato.ui.component.syntaxtextarea.ScrollableTomatoRSyntaxTextArea;
import io.github.clagomess.tomato.ui.component.syntaxtextarea.TomatoRSyntaxTextArea;
import io.github.clagomess.tomato.ui.component.tablemanager.TableManager;
import io.github.clagomess.tomato.ui.main.request.right.cookie.CookieTable;
import lombok.Getter;
import net.miginfocom.swing.MigLayout;
import org.jspecify.annotations.NonNull;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.io.File;

import static javax.swing.SwingUtilities.invokeLater;

@Getter
public class ResponseTabContent extends JPanel {
    private static final Icon MAGIC_WAND_ICON = new BxsMagicWandIcon();
    private static final Icon DOWNLOAD_ICON = new BxDownloadIcon();
    private static final Icon DOTS_VERTICAL_ROUNDED_ICON = new BxDotsVerticalRoundedIcon();

    private final TabKey tabKey;
    private final StatusResponse statusResponse = new StatusResponse();

    private final JButton btnBeautifyResponse = new IconButton(MAGIC_WAND_ICON, "Beautify Response");
    private final JButton btnSaveResponse = new IconButton(DOWNLOAD_ICON, "Save Response");
    private final JButton btnMoreOptions = new IconButton(DOTS_VERTICAL_ROUNDED_ICON, "More Options");

    private TomatoRSyntaxTextArea txtResponse;
    private TableManager<KeyValueTMDto> tblResponseHeader;
    private CookieTable cookieTable;
    private RawTextArea txtHTTPDebug;

    private ResponseDto response = null;

    public ResponseTabContent(
            TabKey tabKey
    ){
        this.tabKey = tabKey;

        setLayout(new MigLayout(
                "insets 5 5 2 2",
                "[grow,fill][][]"
        ));

        add(statusResponse, "width 100%");
        add(btnBeautifyResponse);
        add(btnSaveResponse);
        add(btnMoreOptions, "wrap");

        JTabbedPane tpResponse = new JTabbedPane();
        add(tpResponse, "span, height 100%");

        invokeLater(() -> createTabReponse(tpResponse));
        invokeLater(() -> createTabHeader(tpResponse));
        invokeLater(() -> createTabCookie(tpResponse));
        invokeLater(() -> createTabDebug(tpResponse));

        // configure
        setButtonsEnabled(false);
        btnBeautifyResponse.addActionListener(l -> btnBeautifyResponseAction());
        btnSaveResponse.addActionListener(l -> btnSaveResponseAction());
        btnMoreOptions.addActionListener(l ->
                new ResponseOptionsPopUpMenu(this)
                        .show(btnMoreOptions, 0, 0)
        );
    }

    private void createTabReponse(JTabbedPane tabbedPane){
        txtResponse = new TomatoRSyntaxTextArea();
        tabbedPane.addTab("Response", new ScrollableTomatoRSyntaxTextArea(
                txtResponse,
                new MatteBorder(0, 1, 1, 1, ColorConstant.GRAY)
        ));
    }

    private void createTabHeader(JTabbedPane tabbedPane){
        tblResponseHeader = new TableManager<>(KeyValueTMDto.class);

        var component = new JScrollPane(tblResponseHeader.getTable());
        component.setBorder(new MatteBorder(0, 1, 1, 1, ColorConstant.GRAY));
        tabbedPane.addTab("Header", component);
    }

    private void createTabCookie(JTabbedPane tabbedPane){
        cookieTable = new CookieTable(this.tabKey);
        tabbedPane.addTab("Cookie", cookieTable);
    }

    private void createTabDebug(JTabbedPane tabbedPane){
        txtHTTPDebug = new RawTextArea();
        var component =  RawTextArea.createScroll(txtHTTPDebug);
        tabbedPane.addTab("Debug", component);
    }

    protected void setButtonsEnabled(boolean enabled){
        btnBeautifyResponse.setEnabled(enabled);
        btnSaveResponse.setEnabled(enabled);
        btnMoreOptions.setEnabled(enabled);
    }

    public void reset(){
        setButtonsEnabled(false);
        txtHTTPDebug.reset();
        txtResponse.reset();
        statusResponse.reset();
    }

    public void update(@NonNull ResponseDto response){
        this.response = response;

        new WaitExecution(this)
                .thenEdt(() -> statusResponse.update(response))
                .thenEdt(() -> txtHTTPDebug.setText(response.getRequestDebug()))
                .execute();

        if(!response.isRequestStatus()) return;

        var contentType = response.getHttpResponse().isRenderBodyByContentType()
                ? response.getHttpResponse().getContentType()
                : MediaType.TEXT_PLAIN;

        new WaitExecution(this)
                .thenEdt(() -> txtResponse.setSyntaxStyle(contentType))
                .thenEdt(() -> txtResponse.setText(response.getHttpResponse().getBodyAsString()))
                .thenEdt(() -> setButtonsEnabled(true))
                .thenEdt(() -> tblResponseHeader.getModel().clear())
                .thenEdt(() -> {
                    var itens = response.getHttpResponse().getHeaders().entrySet().stream()
                            .flatMap(entry -> entry.getValue().stream()
                                    .map(value -> new KeyValueTMDto(entry.getKey(), value)))
                            .toList();
                    tblResponseHeader.getModel().addRows(itens);
                })
                .thenEdt(() -> cookieTable.refresh(response.getHttpResponse().getCookies()))
                .execute();
    }

    protected void btnBeautifyResponseAction(){
        new BeautifierDialog(this, response.getHttpResponse().getContentType())
                .beautify(response.getHttpResponse().getBody(), result -> {
                    response.getHttpResponse().setBody(result);

                    SwingUtilities.invokeLater(() -> {
                        txtResponse.setText(response.getHttpResponse().getBodyAsString());
                        txtResponse.setCaretPosition(0);
                        statusResponse.update(response);
                    });
                });
    }

    protected void btnSaveResponseAction(){
        new WaitExecution(this, btnSaveResponse).thenEdt(() -> {
            var file = new FileExport(this);
            file.setSelectedFile(new File(response.getHttpResponse().getBodyDownloadFileName()));
            file.save(response.getHttpResponse().getBody());
        }).execute();
    }
}
