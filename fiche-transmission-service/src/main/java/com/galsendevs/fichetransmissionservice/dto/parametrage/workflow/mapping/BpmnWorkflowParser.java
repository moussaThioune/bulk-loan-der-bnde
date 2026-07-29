package com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping;

import org.springframework.stereotype.Component;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class BpmnWorkflowParser {

    private static final String BPMN_NS = "http://www.omg.org/spec/BPMN/20100524/MODEL";
    private static final String CAMUNDA_NS = "http://camunda.org/schema/1.0/bpmn";

    private static final Pattern SET_VAR_PATTERN =
            Pattern.compile("execution\\.setVariable\\('([^']+)'\\s*,\\s*'([^']*)'\\)");

    public WorkflowDefinitionDto parse(String bpmnXml, String workflowKey, String version) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);

            Document doc = dbf.newDocumentBuilder()
                    .parse(new ByteArrayInputStream(bpmnXml.getBytes(StandardCharsets.UTF_8)));

            Element process = firstByTagNS(doc, BPMN_NS, "process");
            if (process == null) throw new IllegalStateException("BPMN <process> not found");

            String processId = attr(process, "id", workflowKey);
            String processName = attr(process, "name", workflowKey);

            WorkflowDefinitionDto def = new WorkflowDefinitionDto();
            def.setWorkflowVersion(version);

            WorkflowDefinitionDto.Workflow wf = new WorkflowDefinitionDto.Workflow();
            wf.setId(processId);
            wf.setName(processName);
            wf.setVariables(new HashMap<>());

            WorkflowDefinitionDto.Activities activities = new WorkflowDefinitionDto.Activities();

            List<WorkflowDefinitionDto.Node> nodes = new ArrayList<>();
            nodes.addAll(readSimpleNodes(process, "startEvent", "startEvent"));
            nodes.addAll(readSimpleNodes(process, "endEvent", "endEvent"));
            nodes.addAll(readSimpleNodes(process, "exclusiveGateway", "exclusiveGateway"));
            nodes.addAll(readUserTasks(process));
            nodes.addAll(readServiceTasks(process));

            // conditions by gatewayId
            Map<String, List<WorkflowDefinitionDto.Condition>> gatewayConditions = new HashMap<>();

            List<WorkflowDefinitionDto.Flow> flows = readFlows(process, gatewayConditions);

            // attach conditions to gateways
            for (WorkflowDefinitionDto.Node n : nodes) {
                if ("exclusiveGateway".equals(n.getType())) {
                    n.setConditions(gatewayConditions.getOrDefault(n.getId(), List.of()));
                }
            }

            activities.setNodes(nodes);
            activities.setFlows(flows);
            wf.setActivities(activities);
            def.setWorkflow(wf);

            return def;
        } catch (Exception e) {
            throw new IllegalStateException("Cannot parse BPMN XML", e);
        }
    }

    private List<WorkflowDefinitionDto.Node> readSimpleNodes(Element process, String localName, String type) {
        List<Element> els = childrenByLocalName(process, localName);
        List<WorkflowDefinitionDto.Node> out = new ArrayList<>();
        for (Element e : els) {
            WorkflowDefinitionDto.Node n = new WorkflowDefinitionDto.Node();
            n.setId(attr(e, "id", null));
            n.setName(attr(e, "name", null));
            n.setType(type);
            out.add(n);
        }
        return out;
    }

    private List<WorkflowDefinitionDto.Node> readUserTasks(Element process) {
        List<Element> els = childrenByLocalName(process, "userTask");
        List<WorkflowDefinitionDto.Node> out = new ArrayList<>();

        for (Element e : els) {
            WorkflowDefinitionDto.Node n = new WorkflowDefinitionDto.Node();
            n.setId(attr(e, "id", null));
            n.setName(attr(e, "name", null));
            n.setType("userTask");

            String formKey = e.getAttributeNS(CAMUNDA_NS, "formKey");
            if (!formKey.isBlank()) {
                WorkflowDefinitionDto.Ui ui = new WorkflowDefinitionDto.Ui();
                ui.setFormId(formKey.trim());
                ui.setAllowedActions(List.of("SUBMIT"));
                n.setUi(ui);
            }

            n.setOnEnter(parseOnEnterFromExecutionListener(e));
            out.add(n);
        }
        return out;
    }

    private List<WorkflowDefinitionDto.Node> readServiceTasks(Element process) {
        List<Element> els = childrenByLocalName(process, "serviceTask");
        List<WorkflowDefinitionDto.Node> out = new ArrayList<>();

        for (Element e : els) {
            WorkflowDefinitionDto.Node n = new WorkflowDefinitionDto.Node();
            n.setId(attr(e, "id", null));
            n.setName(attr(e, "name", null));
            n.setType("serviceTask");

            String delegateExpr = e.getAttributeNS(CAMUNDA_NS, "delegateExpression"); // ${bean}
            String clazz = e.getAttributeNS(CAMUNDA_NS, "class");

            WorkflowDefinitionDto.Implementation impl = new WorkflowDefinitionDto.Implementation();
            impl.setType("service");

            if (!delegateExpr.isBlank()) {
                impl.setServiceId(normalizeDelegateExpression(delegateExpr));
                impl.setOperation("execute");
            } else if (!clazz.isBlank()) {
                impl.setServiceId(clazz.trim());
                impl.setOperation("execute");
            } else {
                impl.setServiceId("UNKNOWN");
                impl.setOperation("execute");
            }

            n.setImplementation(impl);
            out.add(n);
        }
        return out;
    }

    private List<WorkflowDefinitionDto.Flow> readFlows(Element process,
                                                       Map<String, List<WorkflowDefinitionDto.Condition>> gatewayConditions) {
        List<Element> els = childrenByLocalName(process, "sequenceFlow");
        List<WorkflowDefinitionDto.Flow> out = new ArrayList<>();

        for (Element e : els) {
            String flowId = attr(e, "id", null);
            String from = attr(e, "sourceRef", null);
            String to = attr(e, "targetRef", null);

            String expr = null;
            Element condEl = firstChildByLocalName(e, "conditionExpression");
            if (condEl != null) expr = condEl.getTextContent() == null ? null : condEl.getTextContent().trim();

            WorkflowDefinitionDto.Flow f = new WorkflowDefinitionDto.Flow();
            f.setFrom(from);
            f.setTo(to);

            if (expr != null && !expr.isBlank()) {
                // Convention robuste: conditionId = sequenceFlow.id
                f.setCondition(flowId);

                WorkflowDefinitionDto.Condition c = new WorkflowDefinitionDto.Condition();
                c.setId(flowId);
                c.setExpression(expr); // ex: ${grandTotal >= 1000000}
                gatewayConditions.computeIfAbsent(from, k -> new ArrayList<>()).add(c);
            } else {
                f.setCondition(null);
            }

            out.add(f);
        }

        return out;
    }

    private List<WorkflowDefinitionDto.OnEnterOp> parseOnEnterFromExecutionListener(Element taskEl) {
        List<WorkflowDefinitionDto.OnEnterOp> ops = new ArrayList<>();
        Element ext = firstChildByLocalName(taskEl, "extensionElements");
        if (ext == null) return ops;

        NodeList children = ext.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node n = children.item(i);
            if (!(n instanceof Element el)) continue;

            if (!"executionListener".equals(el.getLocalName())) continue;
            if (!CAMUNDA_NS.equals(el.getNamespaceURI())) continue;

            String event = el.getAttribute("event");
            if (!"start".equalsIgnoreCase(event)) continue;

            String expression = el.getAttribute("expression"); // ${execution.setVariable('status','DRAFT')}
            if (expression == null) continue;

            Matcher m = SET_VAR_PATTERN.matcher(expression);
            if (m.find()) {
                String var = m.group(1);
                String val = m.group(2);

                WorkflowDefinitionDto.OnEnterOp op = new WorkflowDefinitionDto.OnEnterOp();
                op.setOp("set");
                op.setPath("$." + var);
                op.setValue(val);
                ops.add(op);
            }
        }

        return ops;
    }

    private static String normalizeDelegateExpression(String s) {
        String x = s.trim();
        if (x.startsWith("${") && x.endsWith("}")) x = x.substring(2, x.length() - 1).trim();
        return x;
    }

    private static Element firstByTagNS(Document doc, String ns, String local) {
        NodeList nl = doc.getElementsByTagNameNS(ns, local);
        return nl.getLength() == 0 ? null : (Element) nl.item(0);
    }

    private static List<Element> childrenByLocalName(Element parent, String localName) {
        List<Element> out = new ArrayList<>();
        NodeList nl = parent.getChildNodes();
        for (int i = 0; i < nl.getLength(); i++) {
            Node n = nl.item(i);
            if (n instanceof Element el && localName.equals(el.getLocalName())) out.add(el);
        }
        return out;
    }

    private static Element firstChildByLocalName(Element parent, String localName) {
        NodeList nl = parent.getChildNodes();
        for (int i = 0; i < nl.getLength(); i++) {
            Node n = nl.item(i);
            if (n instanceof Element el && localName.equals(el.getLocalName())) return el;
        }
        return null;
    }

    private static String attr(Element el, String name, String def) {
        String v = el.getAttribute(name);
        return (v.isBlank()) ? def : v;
    }
}
