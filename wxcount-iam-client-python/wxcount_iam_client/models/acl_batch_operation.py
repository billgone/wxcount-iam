  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, field_validator
from typing import Any, ClassVar, Dict, List, Optional
from typing_extensions import Annotated
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class AclBatchOperation(BaseModel):
     # noqa: E501
    operation: Annotated[str, Field(strict=True)]
    resource_id: Annotated[str, Field(strict=True)] = Field(alias="resourceId")
    resource_type: Annotated[str, Field(strict=True)] = Field(alias="resourceType")
    role_id: Optional[Annotated[str, Field(strict=True)]] = Field(default=None, alias="roleId")
    scope_resource_id: Annotated[str, Field(strict=True)] = Field(alias="scopeResourceId")
    scope_resource_type: Annotated[str, Field(strict=True)] = Field(alias="scopeResourceType")
    subject_id: Annotated[str, Field(strict=True)] = Field(alias="subjectId")
    subject_type: Annotated[str, Field(strict=True)] = Field(alias="subjectType")
    __properties: ClassVar[List[str]] = ["operation", "resourceId", "resourceType", "roleId", "scopeResourceId", "scopeResourceType", "subjectId", "subjectType"]

    @field_validator('operation')
    def operation_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"grant|deny|clear", value):
            raise ValueError(r"must validate the regular expression /grant|deny|clear/")
        return value

    @field_validator('resource_id')
    def resource_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{1,21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{1,21}/")
        return value

    @field_validator('resource_type')
    def resource_type_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"IAM_USER|IAM_TEAM|IAM_POSITION|IAM_ROLE|KB_CATEGORY|SYS_CONFIG|OAUTH2_CLIENT", value):
            raise ValueError(r"must validate the regular expression /IAM_USER|IAM_TEAM|IAM_POSITION|IAM_ROLE|KB_CATEGORY|SYS_CONFIG|OAUTH2_CLIENT/")
        return value

    @field_validator('role_id')
    def role_id_validate_regular_expression(cls, value):

        if value is None:
            return value

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{21}/")
        return value

    @field_validator('scope_resource_id')
    def scope_resource_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"0|[A-Za-z0-9_-]{21}", value):
            raise ValueError(r"must validate the regular expression /0|[A-Za-z0-9_-]{21}/")
        return value

    @field_validator('scope_resource_type')
    def scope_resource_type_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"NONE|IAM_TEAM", value):
            raise ValueError(r"must validate the regular expression /NONE|IAM_TEAM/")
        return value

    @field_validator('subject_id')
    def subject_id_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"[A-Za-z0-9_-]{21}", value):
            raise ValueError(r"must validate the regular expression /[A-Za-z0-9_-]{21}/")
        return value

    @field_validator('subject_type')
    def subject_type_validate_regular_expression(cls, value):

        if not isinstance(value, str):
            value = str(value)

        if not re.match(r"USER|TEAM|CLIENT", value):
            raise ValueError(r"must validate the regular expression /USER|TEAM|CLIENT/")
        return value

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "operation": obj.get("operation"),
            "resourceId": obj.get("resourceId"),
            "resourceType": obj.get("resourceType"),
            "roleId": obj.get("roleId"),
            "scopeResourceId": obj.get("scopeResourceId"),
            "scopeResourceType": obj.get("scopeResourceType"),
            "subjectId": obj.get("subjectId"),
            "subjectType": obj.get("subjectType")
        })
        return _obj
